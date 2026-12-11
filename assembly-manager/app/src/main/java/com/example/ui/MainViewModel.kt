package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AssemblyManagerApp
import com.example.data.local.AuditLogEntity
import com.example.data.local.CalendarEventEntity
import com.example.data.local.CobeAgendaEntity
import com.example.data.local.CobeDecisionEntity
import com.example.data.local.CongregationEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.DocumentEntity
import com.example.data.local.MembershipEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.NotificationPreferences
import com.example.data.local.PublisherEntity
import com.example.data.local.ServiceGroupEntity
import com.example.data.local.ServiceReportEntity
import com.example.data.local.SupportRequestEntity
import com.example.data.local.SyncOperationEntity
import com.example.data.local.TaskEntity
import com.example.data.local.TerritoryEntity
import com.example.data.local.VcmAssignmentEntity
import com.example.data.local.WeeklyProgramEntity
import com.example.data.remote.RemoteResult
import com.example.data.remote.SupabaseConfig
import com.example.domain.model.AppModule
import com.example.domain.model.AppRole
import com.example.domain.model.AuthMode
import com.example.domain.model.ParticipantSuggestion
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.SyncStatus
import com.example.domain.model.SyncSummary
import com.example.domain.model.UserSession
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.stringsFor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AssemblyManagerApp
    private val repo = app.repository
    private val prefs = app.preferences
    private val supabase = app.supabaseClient
    val exportManager = app.exportManager

    private val _session = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = _session

    private val _isOnline = MutableStateFlow(checkCurrentConnectivity(application))
    val isOnline: StateFlow<Boolean> = _isOnline

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.FR)

    val strings: StateFlow<AppStrings> = language
        .map { stringsFor(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, stringsFor(AppLanguage.FR))

    val notificationPrefs: StateFlow<NotificationPreferences> = prefs.notificationPrefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationPreferences())

    val congregations: StateFlow<List<CongregationEntity>> = repo.observeCongregations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportRequests: StateFlow<List<SupportRequestEntity>> = repo.observeSupportRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncOperations: StateFlow<List<SyncOperationEntity>> = repo.observeSyncOperations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCongregation: StateFlow<CongregationEntity?> = combine(_session, congregations) { sess, list ->
        val id = sess?.activeCongregationId ?: return@combine list.firstOrNull()
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val visibleModules: StateFlow<List<AppModule>> = combine(_session, activeCongregation) { sess, cong ->
        if (sess == null) emptyList()
        else {
            val enabled = cong?.enabledModulesCsv?.split(",")?.filter { it.isNotBlank() }?.toSet()
                ?: AppModule.entries.map { it.key }.toSet()
            RolePermissionMatrix.visibleModules(sess.activeRole, enabled)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncSummary: StateFlow<SyncSummary> = combine(_session, _isOnline, syncOperations) { sess, online, ops ->
        SyncSummary(
            isOnline = online,
            isSupabaseConfigured = SupabaseConfig.isConfigured,
            isDemoMode = sess?.authMode != AuthMode.SUPABASE,
            pendingCount = ops.count { it.status == SyncStatus.PENDING_SYNC.name || it.status == SyncStatus.LOCAL_DEMO.name },
            failedCount = ops.count { it.status == SyncStatus.FAILED.name || it.status == SyncStatus.CONFLICT.name },
            syncedCount = ops.count { it.status == SyncStatus.SYNCED.name },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SyncSummary())

    private val activeCongregationIdFlow = _session.map { it?.activeCongregationId }

    val memberships: StateFlow<List<MembershipEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeMemberships(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Confidential COBE streams: strictly gated by COBE role!
    val cobeAgendas: StateFlow<List<CobeAgendaEntity>> = _session.flatMapLatest { sess ->
        if (sess != null && RolePermissionMatrix.hasPermission(sess.activeRole, Permission.VIEW_COBE_CONFIDENTIAL)) {
            repo.observeCobeAgendas(sess.activeCongregationId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cobeDecisions: StateFlow<List<CobeDecisionEntity>> = _session.flatMapLatest { sess ->
        if (sess != null && RolePermissionMatrix.hasPermission(sess.activeRole, Permission.VIEW_COBE_CONFIDENTIAL)) {
            repo.observeCobeDecisions(sess.activeCongregationId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyPrograms: StateFlow<List<WeeklyProgramEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeWeeklyPrograms(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vcmAssignments: StateFlow<List<VcmAssignmentEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeVcmAssignments(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishers: StateFlow<List<PublisherEntity>> = _session.flatMapLatest { sess ->
        if (sess == null || sess.activeRole == AppRole.CENTRAL_ADMIN) flowOf(emptyList())
        else repo.observePublishers(sess.activeCongregationId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceReports: StateFlow<List<ServiceReportEntity>> = _session.flatMapLatest { sess ->
        if (sess == null || sess.activeRole == AppRole.CENTRAL_ADMIN) flowOf(emptyList())
        else repo.observeServiceReports(sess.activeCongregationId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceGroups: StateFlow<List<ServiceGroupEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeServiceGroups(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val territories: StateFlow<List<TerritoryEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeTerritories(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarEvents: StateFlow<List<CalendarEventEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeCalendarEvents(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeTasks(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = activeCongregationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeNotifications(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documents: StateFlow<List<DocumentEntity>> = _session.flatMapLatest { sess ->
        if (sess == null || sess.activeRole == AppRole.CENTRAL_ADMIN) flowOf(emptyList())
        else repo.observeDocuments(sess.activeCongregationId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = _session.flatMapLatest { sess ->
        if (sess == null) flowOf(emptyList())
        else if (sess.activeRole == AppRole.CENTRAL_ADMIN) repo.observeAuditLogs(null)
        else repo.observeAuditLogs(sess.activeCongregationId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val connectivityCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
        }

        override fun onLost(network: Network) {
            _isOnline.value = checkCurrentConnectivity(getApplication())
        }
    }

    init {
        viewModelScope.launch {
            repo.ensureDemoSeeded()
        }
        registerConnectivityMonitor(application)
    }

    private fun registerConnectivityMonitor(context: Context) {
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.registerDefaultNetworkCallback(connectivityCallback)
        }
    }

    private fun checkCurrentConnectivity(context: Context): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(lang) }
    }

    fun updateNotificationPrefs(newPrefs: NotificationPreferences) {
        viewModelScope.launch { prefs.updateNotificationPrefs(newPrefs) }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun enterDemoMode(role: AppRole, congregationId: String = DemoDataSeeder.CONG_1_ID) {
        viewModelScope.launch {
            repo.ensureDemoSeeded()
            prefs.setActiveCongregationId(congregationId)
            val demoName = when (role) {
                AppRole.CENTRAL_ADMIN -> "Admin Plateforme (Démo)"
                AppRole.LOCAL_ADMIN -> "Claire Moreau (Démo)"
                AppRole.COBE -> "Jean Mukendi (Démo)"
                AppRole.SECRETARY -> "Paul Kabila (Démo)"
                AppRole.VCM_COORDINATOR -> "Marc Ilunga (Démo)"
                AppRole.SERVICE_OVERSEER -> "David Tshibangu (Démo)"
                AppRole.GROUP_OVERSEER -> "André Kabongo (Démo)"
                AppRole.PUBLISHER -> "Sarah Mbuyi (Démo)"
                AppRole.AUTHORIZED_USER -> "Invité Autorisé (Démo)"
            }
            _session.value = UserSession(
                userId = "demo-user-${role.id.lowercase()}",
                email = "${role.id.lowercase()}@demo.local",
                fullName = demoName,
                authMode = AuthMode.DEMO,
                activeCongregationId = congregationId,
                activeRole = role,
                accessToken = null,
            )
            _authError.value = null
        }
    }

    fun signInWithSupabase(email: String, password: String) {
        val currentStrings = strings.value
        val trimmedEmail = email.trim()
        if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
            _authError.value = currentStrings.authErrorInvalidEmail
            return
        }
        if (password.isBlank()) {
            _authError.value = currentStrings.authErrorEmptyPassword
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            when (val res = supabase.signInWithPassword(trimmedEmail, password)) {
                is RemoteResult.Success -> {
                    val userContext = supabase.fetchUserContext(
                        userId = res.data.userId,
                        fallbackName = res.data.email.substringBefore("@"),
                        accessToken = res.data.accessToken,
                    )
                    val firstCong = userContext.congregationId
                        ?: congregations.value.firstOrNull()?.id
                        ?: DemoDataSeeder.CONG_1_ID
                    _session.value = UserSession(
                        userId = res.data.userId,
                        email = res.data.email,
                        fullName = userContext.fullName,
                        authMode = AuthMode.SUPABASE,
                        activeCongregationId = firstCong,
                        activeRole = userContext.role,
                        accessToken = res.data.accessToken,
                    )
                }
                is RemoteResult.Error -> {
                    _authError.value = if (res.isNotConfigured) currentStrings.authSupabaseMissingAction else res.message
                }
            }
            _authBusy.value = false
        }
    }

    fun googleOAuthUrl(): String? = supabase.buildGoogleOAuthUrl()

    fun notifySupabaseMissingForOAuth() {
        _authError.value = strings.value.authSupabaseMissingAction
    }

    fun switchCongregation(congregationId: String) {
        val current = _session.value ?: return
        viewModelScope.launch {
            prefs.setActiveCongregationId(congregationId)
            _session.value = current.copy(activeCongregationId = congregationId)
        }
    }

    fun switchDemoRole(role: AppRole) {
        val current = _session.value ?: return
        if (current.authMode != AuthMode.DEMO) return
        _session.value = current.copy(activeRole = role)
    }

    fun signOut() {
        _session.value = null
    }

    // Domain Actions
    private fun runProtected(block: suspend (UserSession) -> Unit) {
        val sess = _session.value ?: return
        viewModelScope.launch {
            runCatching { block(sess) }
                .onFailure { _snackbarMessage.value = it.message ?: "Action refused" }
        }
    }

    fun createCongregation(name: String, city: String, address: String) = runProtected { sess ->
        repo.createCongregation(sess, name, city, address)
        _snackbarMessage.value = "${strings.value.save}: $name"
    }

    fun updateCongregationStatus(congregation: CongregationEntity, newStatus: String) = runProtected { sess ->
        repo.updateCongregationStatus(sess, congregation, newStatus)
    }

    fun toggleCongregationModule(congregation: CongregationEntity, moduleKey: String) = runProtected { sess ->
        repo.toggleCongregationModule(sess, congregation, moduleKey)
    }

    fun inviteMember(fullName: String, email: String, role: AppRole) = runProtected { sess ->
        repo.inviteLocalMember(sess, fullName, email, role)
        _snackbarMessage.value = "${strings.value.sendInvitation}: $email"
    }

    fun addSupportRequest(code: String, subject: String) = runProtected { sess ->
        repo.addSupportRequest(sess, code, subject)
    }

    fun resolveSupportRequest(item: SupportRequestEntity) = runProtected { sess ->
        repo.resolveSupportRequest(sess, item)
    }

    fun saveCobeAgenda(
        title: String,
        meetingDate: String,
        topics: String,
        chairPerson: String,
        openingPrayer: String,
        closingPrayer: String,
        visitingSpeaker: String,
        publicTalkTitle: String,
    ) = runProtected { sess ->
        repo.saveCobeAgenda(sess, title, meetingDate, topics, chairPerson, openingPrayer, closingPrayer, visitingSpeaker, publicTalkTitle)
    }

    fun saveCobeDecision(summary: String, responsible: String, dueDate: String) = runProtected { sess ->
        repo.saveCobeDecision(sess, summary, responsible, dueDate)
    }

    fun updateCobeDecisionStatus(decision: CobeDecisionEntity, status: String) = runProtected { sess ->
        repo.updateCobeDecisionStatus(sess, decision, status)
    }

    fun suggestVcmParticipants(): List<ParticipantSuggestion> =
        repo.suggestVcmParticipants(publishers.value, vcmAssignments.value)

    fun createWeeklyProgram(weekLabel: String, bibleReading: String, chair: String, openPrayer: String, closePrayer: String) =
        runProtected { sess ->
            repo.createWeeklyProgram(sess, weekLabel, bibleReading, chair, openPrayer, closePrayer)
        }

    fun saveVcmAssignment(
        programId: String,
        section: String,
        partTitle: String,
        durationMinutes: Int,
        assigneeName: String,
        assistantName: String,
        substituteName: String,
        humanValidated: Boolean,
    ) = runProtected { sess ->
        repo.saveVcmAssignment(sess, programId, section, partTitle, durationMinutes, assigneeName, assistantName, substituteName, humanValidated)
    }

    fun validateVcmAssignment(item: VcmAssignmentEntity) = runProtected { sess ->
        repo.validateVcmAssignment(sess, item)
    }

    fun addPublisher(fullName: String, gender: String, status: String, privilege: String, phone: String) =
        runProtected { sess ->
            repo.addPublisher(sess, fullName, gender, status, privilege, phone)
        }

    fun saveServiceReport(publisher: PublisherEntity, month: String, participated: Boolean, hours: Double?, studies: Int, remarks: String) =
        runProtected { sess ->
            repo.saveServiceReport(sess, publisher.id, publisher.fullName, month, participated, hours, studies, remarks)
        }

    fun lockMonth(month: String) = runProtected { sess ->
        repo.lockMonthReports(sess, month)
    }

    fun reopenMonth(month: String, justification: String) = runProtected { sess ->
        repo.reopenMonthReports(sess, month, justification)
    }

    fun addServiceGroup(name: String, overseer: String, assistant: String, location: String, nextVisit: String) =
        runProtected { sess ->
            repo.addServiceGroup(sess, name, overseer, assistant, location, nextVisit)
        }

    fun addTerritory(code: String, description: String, lat: Double, lng: Double) = runProtected { sess ->
        repo.addTerritory(sess, code, description, lat, lng)
    }

    fun assignTerritory(territory: TerritoryEntity, assignee: String) = runProtected { sess ->
        repo.assignTerritory(sess, territory, assignee)
    }

    fun returnTerritory(territory: TerritoryEntity) = runProtected { sess ->
        repo.returnTerritory(sess, territory)
    }

    fun addCalendarEvent(title: String, category: String, dateIso: String, timeLabel: String, location: String) =
        runProtected { sess ->
            repo.addCalendarEvent(sess, title, category, dateIso, timeLabel, location)
        }

    fun addTask(title: String, description: String, assignee: String, dueDate: String, priority: String) =
        runProtected { sess ->
            repo.addTask(sess, title, description, assignee, dueDate, priority)
        }

    fun updateTaskStatus(task: TaskEntity, status: String) = runProtected { sess ->
        repo.updateTaskStatus(sess, task, status)
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repo.markNotificationRead(id) }
    }

    fun exportVcmPdfAndShare(program: WeeklyProgramEntity) {
        val sess = _session.value ?: return
        val congName = activeCongregation.value?.name ?: "Congrégation"
        val items = vcmAssignments.value.filter { it.programId == program.id }
        viewModelScope.launch {
            runCatching {
                val uri = exportManager.generateVcmPdf(congName, program, items)
                repo.registerExportedDocument(sess, "VCM — ${program.weekLabel}", "VCM", "PDF", false)
                exportManager.shareFileUri(uri, "application/pdf", program.weekLabel)
            }.onFailure { _snackbarMessage.value = it.message ?: strings.value.save }
        }
    }

    fun shareVcmWhatsappText(program: WeeklyProgramEntity) {
        val congName = activeCongregation.value?.name ?: "Congrégation"
        val items = vcmAssignments.value.filter { it.programId == program.id }
        val text = buildString {
            appendLine("*ASSEMBLY MANAGER — $congName*")
            appendLine("Programme : ${program.weekLabel}")
            appendLine("Lecture : ${program.bibleReading}")
            appendLine("Président : ${program.chairmanName}")
            appendLine()
            items.forEach { a ->
                val sub = if (a.substituteName.isNotBlank()) " (Rempl. ${a.substituteName})" else ""
                appendLine("• ${a.partTitle} (${a.durationMinutes} min) : ${a.assigneeName}$sub")
            }
        }
        exportManager.shareTextManually(text, program.weekLabel)
    }

    fun exportS21PdfAndShare(publisher: PublisherEntity) {
        val sess = _session.value ?: return
        val congName = activeCongregation.value?.name ?: "Congrégation"
        viewModelScope.launch {
            runCatching {
                val uri = exportManager.generateS21Pdf(congName, publisher, serviceReports.value)
                repo.registerExportedDocument(sess, "S-21 — ${publisher.fullName}", "Secrétariat", "PDF", true)
                exportManager.shareFileUri(uri, "application/pdf", "S-21 ${publisher.fullName}")
            }.onFailure { _snackbarMessage.value = it.message ?: strings.value.save }
        }
    }

    fun exportReportsCsvAndShare() {
        val sess = _session.value ?: return
        val congName = activeCongregation.value?.name ?: "Congrégation"
        viewModelScope.launch {
            runCatching {
                val uri = exportManager.generateReportsCsv(congName, serviceReports.value)
                repo.registerExportedDocument(sess, "Synthèse Secrétariat (Excel/CSV)", "Secrétariat", "CSV", true)
                exportManager.shareFileUri(uri, "text/csv", "Service Reports CSV")
            }.onFailure { _snackbarMessage.value = it.message ?: strings.value.save }
        }
    }

    fun triggerManualSync() {
        val sess = _session.value ?: return
        viewModelScope.launch {
            _snackbarMessage.value = repo.processSyncQueue(sess)
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.unregisterNetworkCallback(connectivityCallback)
        }
    }
}
