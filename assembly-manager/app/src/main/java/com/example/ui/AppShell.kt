package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.AppModule
import com.example.domain.model.AppRole
import com.example.ui.screens.AccountSyncAuditScreen
import com.example.ui.screens.CalendarAndTasksScreen
import com.example.ui.screens.CobeScreen
import com.example.ui.screens.CongregationsAdminScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DocumentsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SecretariatScreen
import com.example.ui.screens.ServiceAndTerritoriesScreen
import com.example.ui.screens.VcmScreen
import com.example.ui.screens.moduleTitle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssemblyManagerRoot(viewModel: MainViewModel) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val strings by viewModel.strings.collectAsStateWithLifecycle()
    val congregations by viewModel.congregations.collectAsStateWithLifecycle()
    val activeCongregation by viewModel.activeCongregation.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    if (session == null) {
        LoginScreen(
            language = language,
            strings = strings,
            congregations = congregations,
            authBusy = authBusy,
            authError = authError,
            onLanguageChange = viewModel::setLanguage,
            onSignInSupabase = viewModel::signInWithSupabase,
            onBuildGoogleOAuthUrl = viewModel::googleOAuthUrl,
            onSupabaseMissingForOAuth = viewModel::notifySupabaseMissingForOAuth,
            onEnterDemo = viewModel::enterDemoMode,
        )
        return
    }

    val currentSession = session!!
    val visibleModules by viewModel.visibleModules.collectAsStateWithLifecycle()
    val syncSummary by viewModel.syncSummary.collectAsStateWithLifecycle()
    val memberships by viewModel.memberships.collectAsStateWithLifecycle()
    val supportRequests by viewModel.supportRequests.collectAsStateWithLifecycle()
    val cobeAgendas by viewModel.cobeAgendas.collectAsStateWithLifecycle()
    val cobeDecisions by viewModel.cobeDecisions.collectAsStateWithLifecycle()
    val weeklyPrograms by viewModel.weeklyPrograms.collectAsStateWithLifecycle()
    val vcmAssignments by viewModel.vcmAssignments.collectAsStateWithLifecycle()
    val publishers by viewModel.publishers.collectAsStateWithLifecycle()
    val serviceReports by viewModel.serviceReports.collectAsStateWithLifecycle()
    val serviceGroups by viewModel.serviceGroups.collectAsStateWithLifecycle()
    val territories by viewModel.territories.collectAsStateWithLifecycle()
    val calendarEvents by viewModel.calendarEvents.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val syncOps by viewModel.syncOperations.collectAsStateWithLifecycle()
    val notificationPrefs by viewModel.notificationPrefs.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: AppModule.DASHBOARD.key
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCongMenu by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    fun navigateToModule(module: AppModule) {
        navController.navigate(module.key) {
            launchSingleTop = true
            popUpTo(AppModule.DASHBOARD.key) { saveState = true }
            restoreState = true
        }
    }

    if (currentRoute != AppModule.DASHBOARD.key) {
        BackHandler {
            navigateToModule(AppModule.DASHBOARD)
        }
    }

    val unreadCount = notifications.count { !it.isRead }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        navigationIcon = {
                            if (!isWideScreen) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("drawer_menu_button"),
                                ) {
                                    Icon(Icons.Outlined.Menu, contentDescription = "Menu")
                                }
                            }
                        },
                        title = {
                            Column {
                                val currentMod = AppModule.entries.firstOrNull { it.key == currentRoute } ?: AppModule.DASHBOARD
                                Text(
                                    text = moduleTitle(currentMod, strings),
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = activeCongregation?.name ?: strings.appTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        actions = {
                            if (currentSession.activeRole != AppRole.CENTRAL_ADMIN && congregations.size > 1) {
                                IconButton(
                                    onClick = { showCongMenu = true },
                                    modifier = Modifier.testTag("switch_congregation_button"),
                                ) {
                                    Icon(Icons.Outlined.SwapHoriz, contentDescription = strings.switchCongregation)
                                }
                                DropdownMenu(
                                    expanded = showCongMenu,
                                    onDismissRequest = { showCongMenu = false },
                                ) {
                                    congregations.forEach { cong ->
                                        DropdownMenuItem(
                                            text = { Text("${cong.name} (${cong.code})") },
                                            onClick = {
                                                viewModel.switchCongregation(cong.id)
                                                showCongMenu = false
                                            },
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { navigateToModule(AppModule.NOTIFICATIONS) },
                                modifier = Modifier.testTag("topbar_notifications_button"),
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadCount > 0) {
                                            Badge { Text("$unreadCount") }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Outlined.Notifications, contentDescription = strings.navNotifications)
                                }
                            }
                        },
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        val bottomTabs = visibleModules.filter {
                            it in listOf(
                                AppModule.DASHBOARD,
                                AppModule.CALENDAR,
                                AppModule.VCM,
                                AppModule.SECRETARIAT,
                                AppModule.CONGREGATIONS,
                                AppModule.ACCOUNT_SYNC,
                            )
                        }.take(4)
                        NavigationBar {
                            bottomTabs.forEach { mod ->
                                NavigationBarItem(
                                    selected = currentRoute == mod.key,
                                    onClick = { navigateToModule(mod) },
                                    icon = { Icon(moduleIcon(mod), contentDescription = moduleTitle(mod, strings)) },
                                    label = {
                                        Text(
                                            moduleTitle(mod, strings),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isWideScreen) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                        ) {
                            visibleModules.forEach { mod ->
                                NavigationRailItem(
                                    selected = currentRoute == mod.key,
                                    onClick = { navigateToModule(mod) },
                                    icon = { Icon(moduleIcon(mod), contentDescription = moduleTitle(mod, strings)) },
                                    label = { Text(moduleTitle(mod, strings), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppModule.DASHBOARD.key,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    ) {
                        composable(AppModule.DASHBOARD.key) {
                            DashboardScreen(
                                session = currentSession,
                                language = language,
                                strings = strings,
                                activeCongregation = activeCongregation,
                                allCongregations = congregations,
                                publishers = publishers,
                                events = calendarEvents,
                                assignments = vcmAssignments,
                                tasks = tasks,
                                reports = serviceReports,
                                notifications = notifications,
                                syncSummary = syncSummary,
                                visibleModules = visibleModules,
                                onNavigate = ::navigateToModule,
                            )
                        }
                        composable(AppModule.CONGREGATIONS.key) {
                            CongregationsAdminScreen(
                                session = currentSession,
                                language = language,
                                strings = strings,
                                congregations = congregations,
                                activeCongregation = activeCongregation,
                                memberships = memberships,
                                supportRequests = supportRequests,
                                onCreateCongregation = viewModel::createCongregation,
                                onUpdateCongregationStatus = viewModel::updateCongregationStatus,
                                onToggleModule = viewModel::toggleCongregationModule,
                                onInviteUser = viewModel::inviteMember,
                                onResolveSupport = viewModel::resolveSupportRequest,
                            )
                        }
                        composable(AppModule.COBE.key) {
                            CobeScreen(
                                session = currentSession,
                                strings = strings,
                                agendas = cobeAgendas,
                                decisions = cobeDecisions,
                                onSaveAgenda = viewModel::saveCobeAgenda,
                                onSaveDecision = viewModel::saveCobeDecision,
                                onUpdateDecisionStatus = viewModel::updateCobeDecisionStatus,
                            )
                        }
                        composable(AppModule.VCM.key) {
                            VcmScreen(
                                session = currentSession,
                                strings = strings,
                                programs = weeklyPrograms,
                                assignments = vcmAssignments,
                                onSuggestParticipants = viewModel::suggestVcmParticipants,
                                onCreateProgram = viewModel::createWeeklyProgram,
                                onSaveAssignment = viewModel::saveVcmAssignment,
                                onValidateAssignment = viewModel::validateVcmAssignment,
                                onExportPdf = viewModel::exportVcmPdfAndShare,
                                onShareWhatsapp = viewModel::shareVcmWhatsappText,
                            )
                        }
                        composable(AppModule.SECRETARIAT.key) {
                            SecretariatScreen(
                                session = currentSession,
                                strings = strings,
                                publishers = publishers,
                                reports = serviceReports,
                                onAddPublisher = viewModel::addPublisher,
                                onSaveReport = viewModel::saveServiceReport,
                                onLockMonth = viewModel::lockMonth,
                                onReopenMonth = viewModel::reopenMonth,
                                onExportS21Pdf = viewModel::exportS21PdfAndShare,
                                onExportCsv = viewModel::exportReportsCsvAndShare,
                            )
                        }
                        composable(AppModule.SERVICE.key) {
                            ServiceAndTerritoriesScreen(
                                initialTab = 0,
                                session = currentSession,
                                strings = strings,
                                groups = serviceGroups,
                                territories = territories,
                                onAddGroup = viewModel::addServiceGroup,
                                onAddTerritory = viewModel::addTerritory,
                                onAssignTerritory = viewModel::assignTerritory,
                                onReturnTerritory = viewModel::returnTerritory,
                            )
                        }
                        composable(AppModule.TERRITORIES.key) {
                            ServiceAndTerritoriesScreen(
                                initialTab = 1,
                                session = currentSession,
                                strings = strings,
                                groups = serviceGroups,
                                territories = territories,
                                onAddGroup = viewModel::addServiceGroup,
                                onAddTerritory = viewModel::addTerritory,
                                onAssignTerritory = viewModel::assignTerritory,
                                onReturnTerritory = viewModel::returnTerritory,
                            )
                        }
                        composable(AppModule.CALENDAR.key) {
                            CalendarAndTasksScreen(
                                initialTab = 0,
                                session = currentSession,
                                strings = strings,
                                events = calendarEvents,
                                tasks = tasks,
                                onAddEvent = viewModel::addCalendarEvent,
                                onAddTask = viewModel::addTask,
                                onUpdateTaskStatus = viewModel::updateTaskStatus,
                            )
                        }
                        composable(AppModule.TASKS.key) {
                            CalendarAndTasksScreen(
                                initialTab = 1,
                                session = currentSession,
                                strings = strings,
                                events = calendarEvents,
                                tasks = tasks,
                                onAddEvent = viewModel::addCalendarEvent,
                                onAddTask = viewModel::addTask,
                                onUpdateTaskStatus = viewModel::updateTaskStatus,
                            )
                        }
                        composable(AppModule.NOTIFICATIONS.key) {
                            NotificationsScreen(
                                strings = strings,
                                notifications = notifications,
                                prefs = notificationPrefs,
                                onMarkRead = viewModel::markNotificationRead,
                                onUpdatePrefs = viewModel::updateNotificationPrefs,
                            )
                        }
                        composable(AppModule.DOCUMENTS.key) {
                            DocumentsScreen(
                                strings = strings,
                                documents = documents,
                                onExportReportsCsv = viewModel::exportReportsCsvAndShare,
                            )
                        }
                        composable(AppModule.ACCOUNT_SYNC.key) {
                            AccountSyncAuditScreen(
                                session = currentSession,
                                language = language,
                                strings = strings,
                                syncSummary = syncSummary,
                                syncOps = syncOps,
                                auditLogs = auditLogs,
                                onLanguageChange = viewModel::setLanguage,
                                onSwitchDemoRole = viewModel::switchDemoRole,
                                onTriggerSync = viewModel::triggerManualSync,
                                onSignOut = viewModel::signOut,
                            )
                        }
                    }
                }
            }
        }

        if (isWideScreen) {
            mainScaffold()
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                        ) {
                            Text(strings.appTitle, style = MaterialTheme.typography.headlineMedium)
                            Text(currentSession.activeRole.label(language), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.padding(6.dp))
                            HorizontalDivider()
                            Spacer(Modifier.padding(6.dp))
                            visibleModules.forEach { mod ->
                                NavigationDrawerItem(
                                    selected = currentRoute == mod.key,
                                    onClick = {
                                        navigateToModule(mod)
                                        scope.launch { drawerState.close() }
                                    },
                                    icon = { Icon(moduleIcon(mod), contentDescription = null) },
                                    label = { Text(moduleTitle(mod, strings)) },
                                    modifier = Modifier.testTag("drawer_item_${mod.key}"),
                                )
                            }
                        }
                    }
                },
                content = mainScaffold,
            )
        }
    }
}

private fun moduleIcon(module: AppModule): ImageVector = when (module) {
    AppModule.DASHBOARD -> Icons.Outlined.Dashboard
    AppModule.CONGREGATIONS -> Icons.Outlined.Domain
    AppModule.COBE -> Icons.Outlined.Lock
    AppModule.VCM -> Icons.Outlined.AssignmentTurnedIn
    AppModule.SECRETARIAT -> Icons.Outlined.FolderShared
    AppModule.SERVICE -> Icons.Outlined.Group
    AppModule.TERRITORIES -> Icons.Outlined.Map
    AppModule.CALENDAR -> Icons.Outlined.CalendarMonth
    AppModule.TASKS -> Icons.Outlined.CheckCircle
    AppModule.NOTIFICATIONS -> Icons.Outlined.Notifications
    AppModule.DOCUMENTS -> Icons.Outlined.Description
    AppModule.ACCOUNT_SYNC -> Icons.Outlined.AdminPanelSettings
}
