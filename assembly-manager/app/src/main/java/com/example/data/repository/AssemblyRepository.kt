package com.example.data.repository

import com.example.data.local.AssemblyDao
import com.example.data.local.AuditLogEntity
import com.example.data.local.CalendarEventEntity
import com.example.data.local.CobeAgendaEntity
import com.example.data.local.CobeDecisionEntity
import com.example.data.local.CongregationEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.DocumentEntity
import com.example.data.local.MembershipEntity
import com.example.data.local.NotificationEntity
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
import com.example.data.remote.SupabaseClient
import com.example.data.remote.SupabaseConfig
import com.example.domain.model.AppRole
import com.example.domain.model.AuthMode
import com.example.domain.model.ParticipantSuggestion
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.SyncStatus
import com.example.domain.model.UserSession
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import java.util.UUID

class AssemblyRepository(
    private val dao: AssemblyDao,
    private val supabaseClient: SupabaseClient,
) {
    suspend fun ensureDemoSeeded() {
        DemoDataSeeder.seedIfEmpty(dao)
    }

    fun observeCongregations(): Flow<List<CongregationEntity>> = dao.observeCongregations()
    fun observeMemberships(congregationId: String) = dao.observeMemberships(congregationId)
    fun observeCobeAgendas(congregationId: String) = dao.observeCobeAgendas(congregationId)
    fun observeCobeDecisions(congregationId: String) = dao.observeCobeDecisions(congregationId)
    fun observeWeeklyPrograms(congregationId: String) = dao.observeWeeklyPrograms(congregationId)
    fun observeVcmAssignments(congregationId: String) = dao.observeVcmAssignments(congregationId)
    fun observePublishers(congregationId: String) = dao.observePublishers(congregationId)
    fun observeServiceReports(congregationId: String) = dao.observeServiceReports(congregationId)
    fun observeServiceGroups(congregationId: String) = dao.observeServiceGroups(congregationId)
    fun observeTerritories(congregationId: String) = dao.observeTerritories(congregationId)
    fun observeCalendarEvents(congregationId: String) = dao.observeCalendarEvents(congregationId)
    fun observeTasks(congregationId: String) = dao.observeTasks(congregationId)
    fun observeNotifications(congregationId: String) = dao.observeNotifications(congregationId)
    fun observeDocuments(congregationId: String) = dao.observeDocuments(congregationId)
    fun observeAuditLogs(congregationId: String?) = dao.observeAuditLogs(congregationId)
    fun observeSyncOperations() = dao.observeSyncOperations()
    fun observeSupportRequests() = dao.observeSupportRequests()

    private fun requirePermission(session: UserSession, permission: Permission) {
        check(RolePermissionMatrix.hasPermission(session.activeRole, permission)) {
            "Permission denied: ${session.activeRole.id} lacks ${permission.name}"
        }
    }

    private suspend fun enqueueSyncAndAudit(
        session: UserSession,
        entityType: String,
        entityId: String,
        operation: String,
        payload: JSONObject,
        auditAction: String? = null,
        justification: String? = null,
        congregationIdOverride: String? = session.activeCongregationId,
    ) {
        val syncStatus = if (session.authMode == AuthMode.DEMO || !SupabaseConfig.isConfigured) {
            SyncStatus.LOCAL_DEMO.name
        } else {
            SyncStatus.PENDING_SYNC.name
        }
        dao.upsertSyncOperation(
            SyncOperationEntity(
                id = UUID.randomUUID().toString(),
                congregationId = congregationIdOverride,
                entityType = entityType,
                entityId = entityId,
                operation = operation,
                payloadJson = payload.toString(),
                status = syncStatus,
            )
        )
        if (auditAction != null) {
            dao.insertAuditLog(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    congregationId = congregationIdOverride,
                    actorName = session.fullName,
                    actorRole = session.activeRole.id,
                    action = auditAction,
                    entityType = entityType,
                    justification = justification,
                )
            )
        }
    }

    suspend fun createCongregation(
        session: UserSession,
        name: String,
        city: String,
        address: String,
    ) {
        requirePermission(session, Permission.MANAGE_PLATFORM_CONGREGATIONS)
        val cleanName = name.trim()
        require(cleanName.isNotBlank())
        val id = "cong-${UUID.randomUUID().toString().take(8)}"
        val code = "AM-${(100..999).random()}"
        val entity = CongregationEntity(
            id = id,
            code = code,
            name = cleanName,
            city = city.trim(),
            country = "",
            address = address.trim(),
            status = "active",
            enabledModulesCsv = "dashboard,cobe,vcm,secretariat,service,territories,calendar,tasks,notifications,documents",
        )
        dao.upsertCongregation(entity)
        enqueueSyncAndAudit(
            session = session,
            entityType = "congregations",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("code", code).put("name", cleanName),
            auditAction = "CREATE_CONGREGATION",
            congregationIdOverride = null,
        )
    }

    suspend fun updateCongregationStatus(
        session: UserSession,
        congregation: CongregationEntity,
        newStatus: String,
    ) {
        requirePermission(session, Permission.MANAGE_PLATFORM_CONGREGATIONS)
        val updated = congregation.copy(status = newStatus, updatedAt = System.currentTimeMillis())
        dao.upsertCongregation(updated)
        enqueueSyncAndAudit(
            session = session,
            entityType = "congregations",
            entityId = congregation.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", congregation.id).put("status", newStatus),
            auditAction = "SET_CONGREGATION_STATUS_$newStatus",
            congregationIdOverride = null,
        )
    }

    suspend fun toggleCongregationModule(
        session: UserSession,
        congregation: CongregationEntity,
        moduleKey: String,
    ) {
        requirePermission(session, Permission.MANAGE_LOCAL_USERS_ROLES)
        val set = congregation.enabledModulesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (!set.add(moduleKey)) set.remove(moduleKey)
        val updated = congregation.copy(
            enabledModulesCsv = set.joinToString(","),
            updatedAt = System.currentTimeMillis(),
        )
        dao.upsertCongregation(updated)
        enqueueSyncAndAudit(
            session = session,
            entityType = "congregations",
            entityId = congregation.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", congregation.id).put("enabled_modules", updated.enabledModulesCsv),
            auditAction = "TOGGLE_MODULE_$moduleKey",
        )
    }

    suspend fun inviteLocalMember(
        session: UserSession,
        fullName: String,
        email: String,
        role: AppRole,
    ) {
        requirePermission(session, Permission.MANAGE_LOCAL_USERS_ROLES)
        val id = "mem-${UUID.randomUUID().toString().take(8)}"
        val entity = MembershipEntity(
            id = id,
            congregationId = session.activeCongregationId,
            userId = "invited-$id",
            userEmail = email.trim(),
            fullName = fullName.trim(),
            roleId = role.id,
            status = "invited",
        )
        dao.upsertMembership(entity)
        enqueueSyncAndAudit(
            session = session,
            entityType = "invitations",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("email", email).put("role_id", role.id),
            auditAction = "INVITE_USER_${role.id}",
        )
    }

    suspend fun addSupportRequest(session: UserSession, congregationCode: String, subject: String) {
        val id = "sup-${UUID.randomUUID().toString().take(8)}"
        dao.upsertSupportRequest(SupportRequestEntity(id, congregationCode, subject.trim(), "open"))
        enqueueSyncAndAudit(
            session = session,
            entityType = "support_requests",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("subject", subject.trim()),
            auditAction = "OPEN_SUPPORT_TICKET",
            congregationIdOverride = null,
        )
    }

    suspend fun resolveSupportRequest(session: UserSession, item: SupportRequestEntity) {
        requirePermission(session, Permission.MANAGE_PLATFORM_CONGREGATIONS)
        dao.upsertSupportRequest(item.copy(status = "resolved"))
        enqueueSyncAndAudit(
            session = session,
            entityType = "support_requests",
            entityId = item.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", item.id).put("status", "resolved"),
            auditAction = "RESOLVE_SUPPORT_TICKET",
            congregationIdOverride = null,
        )
    }

    // COBE (Strict confidentiality)
    suspend fun saveCobeAgenda(
        session: UserSession,
        title: String,
        meetingDate: String,
        topics: String,
        chairPerson: String,
        openingPrayer: String,
        closingPrayer: String,
        visitingSpeaker: String,
        publicTalkTitle: String,
    ) {
        requirePermission(session, Permission.WRITE_COBE_CONFIDENTIAL)
        val id = "cobe-ag-${UUID.randomUUID().toString().take(8)}"
        dao.upsertCobeAgenda(
            CobeAgendaEntity(
                id = id,
                congregationId = session.activeCongregationId,
                title = title.trim(),
                meetingDate = meetingDate.trim(),
                topics = topics.trim(),
                chairPerson = chairPerson.trim(),
                openingPrayer = openingPrayer.trim(),
                closingPrayer = closingPrayer.trim(),
                visitingSpeaker = visitingSpeaker.trim(),
                publicTalkTitle = publicTalkTitle.trim(),
                isConfidential = true,
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "meeting_agendas",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("confidential", true),
            auditAction = "CREATE_COBE_AGENDA",
        )
    }

    suspend fun saveCobeDecision(
        session: UserSession,
        summary: String,
        responsibleName: String,
        dueDate: String,
    ) {
        requirePermission(session, Permission.WRITE_COBE_CONFIDENTIAL)
        val id = "dec-${UUID.randomUUID().toString().take(8)}"
        dao.upsertCobeDecision(
            CobeDecisionEntity(
                id = id,
                congregationId = session.activeCongregationId,
                summary = summary.trim(),
                responsibleName = responsibleName.trim(),
                dueDate = dueDate.trim(),
                status = "todo",
                isConfidential = true,
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "meeting_decisions",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("confidential", true),
            auditAction = "CREATE_COBE_DECISION",
        )
    }

    suspend fun updateCobeDecisionStatus(session: UserSession, decision: CobeDecisionEntity, newStatus: String) {
        requirePermission(session, Permission.WRITE_COBE_CONFIDENTIAL)
        dao.upsertCobeDecision(decision.copy(status = newStatus, updatedAt = System.currentTimeMillis()))
        enqueueSyncAndAudit(
            session = session,
            entityType = "meeting_decisions",
            entityId = decision.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", decision.id).put("status", newStatus),
            auditAction = "UPDATE_COBE_DECISION_$newStatus",
        )
    }

    // VCM with anti-repetition suggestion engine
    fun suggestVcmParticipants(
        publishers: List<PublisherEntity>,
        existingAssignments: List<VcmAssignmentEntity>,
    ): List<ParticipantSuggestion> {
        val counts = existingAssignments.groupingBy { it.assigneeName }.eachCount()
        return publishers
            .filter { it.isActive }
            .map { pub ->
                val count = counts[pub.fullName] ?: 0
                val reason = if (count == 0) {
                    "Disponible • Aucune attribution récente"
                } else {
                    "$count attribution(s) récente(s)"
                }
                ParticipantSuggestion(pub.id, pub.fullName, count, reason)
            }
            .sortedWith(compareBy<ParticipantSuggestion> { it.recentAssignmentCount }.thenBy { it.fullName })
    }

    suspend fun createWeeklyProgram(
        session: UserSession,
        weekLabel: String,
        bibleReading: String,
        chairmanName: String,
        openingPrayer: String,
        closingPrayer: String,
    ) {
        requirePermission(session, Permission.WRITE_VCM)
        val id = "prog-${UUID.randomUUID().toString().take(8)}"
        dao.upsertWeeklyProgram(
            WeeklyProgramEntity(
                id = id,
                congregationId = session.activeCongregationId,
                weekLabel = weekLabel.trim(),
                bibleReading = bibleReading.trim(),
                chairmanName = chairmanName.trim(),
                openingPrayer = openingPrayer.trim(),
                closingPrayer = closingPrayer.trim(),
                isPublished = true,
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "weekly_programs",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("week_label", weekLabel),
            auditAction = "CREATE_VCM_PROGRAM",
        )
    }

    suspend fun saveVcmAssignment(
        session: UserSession,
        programId: String,
        section: String,
        partTitle: String,
        durationMinutes: Int,
        assigneeName: String,
        assistantName: String,
        substituteName: String,
        humanValidated: Boolean,
    ) {
        requirePermission(session, Permission.WRITE_VCM)
        val id = "vcm-${UUID.randomUUID().toString().take(8)}"
        dao.upsertVcmAssignment(
            VcmAssignmentEntity(
                id = id,
                congregationId = session.activeCongregationId,
                programId = programId,
                section = section.trim(),
                partTitle = partTitle.trim(),
                durationMinutes = durationMinutes,
                assigneeName = assigneeName.trim(),
                assistantName = assistantName.trim(),
                substituteName = substituteName.trim(),
                humanValidated = humanValidated,
                status = if (humanValidated) "confirmed" else "pending",
            )
        )
        dao.upsertNotification(
            NotificationEntity(
                id = "not-${UUID.randomUUID().toString().take(8)}",
                congregationId = session.activeCongregationId,
                category = "assignment",
                title = partTitle.trim(),
                body = "$assigneeName ($section)",
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "meeting_assignments",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("human_validated", humanValidated),
            auditAction = "SAVE_VCM_ASSIGNMENT",
        )
    }

    suspend fun validateVcmAssignment(session: UserSession, assignment: VcmAssignmentEntity) {
        requirePermission(session, Permission.WRITE_VCM)
        dao.upsertVcmAssignment(
            assignment.copy(humanValidated = true, status = "confirmed", updatedAt = System.currentTimeMillis())
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "meeting_assignments",
            entityId = assignment.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", assignment.id).put("human_validated", true),
            auditAction = "HUMAN_VALIDATE_VCM_ASSIGNMENT",
        )
    }

    // Secretariat
    suspend fun addPublisher(
        session: UserSession,
        fullName: String,
        gender: String,
        serviceStatus: String,
        privilege: String,
        phone: String,
    ) {
        requirePermission(session, Permission.WRITE_PUBLISHERS)
        val id = "pub-${UUID.randomUUID().toString().take(8)}"
        dao.upsertPublisher(
            PublisherEntity(
                id = id,
                congregationId = session.activeCongregationId,
                fullName = fullName.trim(),
                gender = gender,
                serviceStatus = serviceStatus,
                privilege = privilege,
                groupId = null,
                phone = phone.trim(),
                email = "",
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "publishers",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("service_status", serviceStatus),
            auditAction = "CREATE_PUBLISHER",
        )
    }

    suspend fun saveServiceReport(
        session: UserSession,
        publisherId: String,
        publisherName: String,
        month: String,
        participated: Boolean,
        hours: Double?,
        bibleStudies: Int,
        remarks: String,
    ) {
        val canWrite = RolePermissionMatrix.hasPermission(session.activeRole, Permission.WRITE_PUBLISHERS) ||
            RolePermissionMatrix.hasPermission(session.activeRole, Permission.SUBMIT_OWN_REPORT)
        check(canWrite) { "Permission denied" }
        val id = "rep-${UUID.randomUUID().toString().take(8)}"
        dao.upsertServiceReport(
            ServiceReportEntity(
                id = id,
                congregationId = session.activeCongregationId,
                publisherId = publisherId,
                publisherName = publisherName,
                reportMonth = month,
                participated = participated,
                hours = hours,
                bibleStudies = bibleStudies,
                remarks = remarks.trim(),
                isLocked = false,
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "service_reports",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("month", month),
            auditAction = "SUBMIT_SERVICE_REPORT",
        )
    }

    suspend fun lockMonthReports(session: UserSession, month: String) {
        requirePermission(session, Permission.LOCK_MONTHLY_REPORTS)
        dao.lockMonthReports(session.activeCongregationId, month, System.currentTimeMillis())
        enqueueSyncAndAudit(
            session = session,
            entityType = "service_reports",
            entityId = month,
            operation = "UPDATE",
            payload = JSONObject().put("month", month).put("is_locked", true),
            auditAction = "LOCK_MONTHLY_REPORTS_$month",
        )
    }

    suspend fun reopenMonthReports(session: UserSession, month: String, justification: String) {
        requirePermission(session, Permission.REOPEN_LOCKED_REPORTS)
        require(justification.trim().length >= 6) { "Justification required" }
        dao.reopenMonthReports(session.activeCongregationId, month, justification.trim(), System.currentTimeMillis())
        enqueueSyncAndAudit(
            session = session,
            entityType = "service_reports",
            entityId = month,
            operation = "UPDATE",
            payload = JSONObject().put("month", month).put("is_locked", false),
            auditAction = "REOPEN_MONTHLY_REPORTS_$month",
            justification = justification.trim(),
        )
    }

    // Service Groups & Territories
    suspend fun addServiceGroup(
        session: UserSession,
        name: String,
        overseerName: String,
        assistantName: String,
        location: String,
        nextVisitDate: String,
    ) {
        requirePermission(session, Permission.MANAGE_SERVICE_GROUPS)
        val id = "grp-${UUID.randomUUID().toString().take(8)}"
        dao.upsertServiceGroup(
            ServiceGroupEntity(id, session.activeCongregationId, name.trim(), overseerName.trim(), assistantName.trim(), location.trim(), nextVisitDate.trim())
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "service_groups",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("name", name),
            auditAction = "CREATE_SERVICE_GROUP",
        )
    }

    suspend fun addTerritory(
        session: UserSession,
        code: String,
        description: String,
        lat: Double,
        lng: Double,
    ) {
        requirePermission(session, Permission.MANAGE_TERRITORIES)
        val id = "ter-${UUID.randomUUID().toString().take(8)}"
        dao.upsertTerritory(
            TerritoryEntity(
                id = id,
                congregationId = session.activeCongregationId,
                territoryCode = code.trim(),
                description = description.trim(),
                status = "available",
                assignedToName = null,
                assignedDate = null,
                lastCompletedDate = null,
                centerLat = lat,
                centerLng = lng,
                coveragePercent = 0,
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "territories",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("territory_code", code.trim()),
            auditAction = "CREATE_TERRITORY",
        )
    }

    suspend fun assignTerritory(session: UserSession, territory: TerritoryEntity, assigneeName: String) {
        requirePermission(session, Permission.MANAGE_TERRITORIES)
        val today = DateUtils.todayIso()
        dao.upsertTerritory(
            territory.copy(
                status = "assigned",
                assignedToName = assigneeName.trim(),
                assignedDate = today,
                updatedAt = System.currentTimeMillis(),
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "territories",
            entityId = territory.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", territory.id).put("status", "assigned"),
            auditAction = "ASSIGN_TERRITORY_${territory.territoryCode}",
        )
    }

    suspend fun returnTerritory(session: UserSession, territory: TerritoryEntity) {
        requirePermission(session, Permission.MANAGE_TERRITORIES)
        dao.upsertTerritory(
            territory.copy(
                status = "completed",
                assignedToName = null,
                lastCompletedDate = DateUtils.todayIso(),
                coveragePercent = 100,
                updatedAt = System.currentTimeMillis(),
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "territories",
            entityId = territory.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", territory.id).put("status", "completed"),
            auditAction = "RETURN_TERRITORY_${territory.territoryCode}",
        )
    }

    // Calendar & Tasks
    suspend fun addCalendarEvent(
        session: UserSession,
        title: String,
        category: String,
        dateIso: String,
        timeLabel: String,
        location: String,
    ) {
        requirePermission(session, Permission.WRITE_CALENDAR)
        val id = "cal-${UUID.randomUUID().toString().take(8)}"
        dao.upsertCalendarEvent(
            CalendarEventEntity(id, session.activeCongregationId, title.trim(), category, dateIso.trim(), timeLabel.trim(), location.trim())
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "calendar_events",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("title", title.trim()),
        )
    }

    suspend fun addTask(
        session: UserSession,
        title: String,
        description: String,
        assigneeName: String,
        dueDate: String,
        priority: String,
    ) {
        requirePermission(session, Permission.MANAGE_TASKS)
        val id = "tsk-${UUID.randomUUID().toString().take(8)}"
        dao.upsertTask(
            TaskEntity(
                id = id,
                congregationId = session.activeCongregationId,
                title = title.trim(),
                description = description.trim(),
                assigneeName = assigneeName.trim(),
                startDate = DateUtils.todayIso(),
                dueDate = dueDate.trim(),
                priority = priority,
                status = "todo",
                comments = "",
            )
        )
        enqueueSyncAndAudit(
            session = session,
            entityType = "tasks",
            entityId = id,
            operation = "INSERT",
            payload = JSONObject().put("id", id).put("title", title.trim()),
        )
    }

    suspend fun updateTaskStatus(session: UserSession, task: TaskEntity, status: String) {
        requirePermission(session, Permission.MANAGE_TASKS)
        dao.upsertTask(task.copy(status = status, updatedAt = System.currentTimeMillis()))
        enqueueSyncAndAudit(
            session = session,
            entityType = "tasks",
            entityId = task.id,
            operation = "UPDATE",
            payload = JSONObject().put("id", task.id).put("status", status),
        )
    }

    suspend fun markNotificationRead(id: String) = dao.markNotificationRead(id)

    suspend fun registerExportedDocument(session: UserSession, title: String, category: String, format: String, confidential: Boolean) {
        requirePermission(session, Permission.EXPORT_DOCUMENTS)
        val id = "doc-${UUID.randomUUID().toString().take(8)}"
        dao.upsertDocument(DocumentEntity(id, session.activeCongregationId, title, category, format, confidential))
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                congregationId = session.activeCongregationId,
                actorName = session.fullName,
                actorRole = session.activeRole.id,
                action = "EXPORT_${format}_DOCUMENT",
                entityType = "documents",
                justification = title,
            )
        )
    }

    // Real Sync Queue Processor — NEVER marks SYNCED unless Supabase returns HTTP 2xx!
    suspend fun processSyncQueue(session: UserSession): String {
        if (session.authMode == AuthMode.DEMO || !SupabaseConfig.isConfigured || session.accessToken.isNullOrBlank()) {
            return "Sync skipped: Supabase credentials not configured (Demo / Local mode)."
        }
        val pending = dao.getPendingSyncOperations()
        if (pending.isEmpty()) return "Queue is empty."
        var synced = 0
        var failed = 0
        for (op in pending) {
            when (val res = supabaseClient.pushSyncRecord(op.entityType, op.payloadJson, session.accessToken)) {
                is RemoteResult.Success -> {
                    synced++
                    dao.upsertSyncOperation(
                        op.copy(status = SyncStatus.SYNCED.name, syncedAt = System.currentTimeMillis(), errorMessage = null)
                    )
                }
                is RemoteResult.Error -> {
                    failed++
                    dao.upsertSyncOperation(
                        op.copy(status = SyncStatus.FAILED.name, errorMessage = res.message)
                    )
                }
            }
        }
        return "Synced: $synced • Failed: $failed"
    }
}
