package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CalendarEventEntity
import com.example.data.local.CongregationEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PublisherEntity
import com.example.data.local.ServiceReportEntity
import com.example.data.local.TaskEntity
import com.example.data.local.VcmAssignmentEntity
import com.example.domain.model.AppModule
import com.example.domain.model.AppRole
import com.example.domain.model.SyncSummary
import com.example.domain.model.UserSession
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyncAndDemoBanner

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    session: UserSession,
    language: AppLanguage,
    strings: AppStrings,
    activeCongregation: CongregationEntity?,
    allCongregations: List<CongregationEntity>,
    publishers: List<PublisherEntity>,
    events: List<CalendarEventEntity>,
    assignments: List<VcmAssignmentEntity>,
    tasks: List<TaskEntity>,
    reports: List<ServiceReportEntity>,
    notifications: List<NotificationEntity>,
    syncSummary: SyncSummary,
    visibleModules: List<AppModule>,
    onNavigate: (AppModule) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            SyncAndDemoBanner(syncSummary = syncSummary, strings = strings)
        }

        item {
            EditorialCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Text(
                    text = "${strings.welcomeBack}, ${session.fullName}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${strings.activeRoleLabel}: ${session.activeRole.label(language)}" +
                        (activeCongregation?.let { " • ${it.name}" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (session.activeRole == AppRole.CENTRAL_ADMIN) {
            item {
                EditorialCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Security, contentDescription = null)
                        Text(strings.centralAdminNotice, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(strings.centralAdminPrivacyRule, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // KPI Grid
        item {
            val isCentral = session.activeRole == AppRole.CENTRAL_ADMIN
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 2,
            ) {
                if (isCentral) {
                    KpiStatCard(
                        label = strings.navCongregations,
                        value = "${allCongregations.size}",
                        icon = Icons.Outlined.Domain,
                        modifier = Modifier.weight(1f).testTag("kpi_congregations"),
                        onClick = { onNavigate(AppModule.CONGREGATIONS) },
                    )
                    KpiStatCard(
                        label = strings.statusActive,
                        value = "${allCongregations.count { it.status == "active" }}",
                        icon = Icons.Outlined.CheckCircle,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppModule.CONGREGATIONS) },
                    )
                } else {
                    KpiStatCard(
                        label = strings.kpiPublishers,
                        value = "${publishers.size}",
                        icon = Icons.Outlined.Group,
                        modifier = Modifier.weight(1f).testTag("kpi_publishers"),
                        onClick = {
                            if (visibleModules.contains(AppModule.SECRETARIAT)) onNavigate(AppModule.SECRETARIAT)
                        },
                    )
                    KpiStatCard(
                        label = strings.kpiUpcomingMeetings,
                        value = "${events.size}",
                        icon = Icons.Outlined.CalendarMonth,
                        modifier = Modifier.weight(1f).testTag("kpi_meetings"),
                        onClick = { onNavigate(AppModule.CALENDAR) },
                    )
                    KpiStatCard(
                        label = strings.kpiPendingAssignments,
                        value = "${assignments.count { !it.humanValidated }}",
                        icon = Icons.Outlined.AssignmentTurnedIn,
                        modifier = Modifier.weight(1f).testTag("kpi_assignments"),
                        onClick = {
                            if (visibleModules.contains(AppModule.VCM)) onNavigate(AppModule.VCM)
                        },
                    )
                    KpiStatCard(
                        label = strings.kpiActiveTasks,
                        value = "${tasks.count { it.status != "done" }}",
                        icon = Icons.Outlined.CheckCircle,
                        modifier = Modifier.weight(1f).testTag("kpi_tasks"),
                        onClick = {
                            if (visibleModules.contains(AppModule.TASKS)) onNavigate(AppModule.TASKS)
                        },
                    )
                    KpiStatCard(
                        label = strings.kpiMonthlyReports,
                        value = "${reports.size}",
                        icon = Icons.Outlined.Summarize,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (visibleModules.contains(AppModule.SECRETARIAT)) onNavigate(AppModule.SECRETARIAT)
                        },
                    )
                }
                KpiStatCard(
                    label = strings.kpiSyncQueue,
                    value = "${syncSummary.pendingCount}",
                    icon = Icons.Outlined.Sync,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ACCOUNT_SYNC) },
                )
            }
        }

        // Quick Module Shortcuts
        item {
            SectionHeader(title = strings.quickActionsTitle)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                visibleModules.filter { it != AppModule.DASHBOARD }.forEach { module ->
                    AssistChip(
                        onClick = { onNavigate(module) },
                        label = { Text(moduleTitle(module, strings)) },
                        modifier = Modifier.testTag("quick_chip_${module.key}"),
                    )
                }
            }
        }

        // Upcoming Events
        if (session.activeRole != AppRole.CENTRAL_ADMIN && events.isNotEmpty()) {
            item {
                SectionHeader(title = strings.upcomingScheduleTitle)
            }
            items(events.take(3), key = { it.id }) { event ->
                EditorialCard(onClick = { onNavigate(AppModule.CALENDAR) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(event.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${event.dateIso} • ${event.timeLabel} • ${event.location}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Recent Notifications
        if (notifications.isNotEmpty()) {
            item {
                SectionHeader(title = strings.recentNotificationsTitle)
            }
            items(notifications.take(3), key = { it.id }) { notif ->
                EditorialCard(onClick = { onNavigate(AppModule.NOTIFICATIONS) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = if (notif.isRead) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.secondary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                notif.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (notif.isRead) FontWeight.Normal else FontWeight.SemiBold,
                            )
                            Text(notif.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun KpiStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    EditorialCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

fun moduleTitle(module: AppModule, strings: AppStrings): String = when (module) {
    AppModule.DASHBOARD -> strings.navDashboard
    AppModule.CONGREGATIONS -> strings.navCongregations
    AppModule.COBE -> strings.navCobe
    AppModule.VCM -> strings.navVcm
    AppModule.SECRETARIAT -> strings.navSecretariat
    AppModule.SERVICE -> strings.navService
    AppModule.TERRITORIES -> strings.navTerritories
    AppModule.CALENDAR -> strings.navCalendar
    AppModule.TASKS -> strings.navTasks
    AppModule.NOTIFICATIONS -> strings.navNotifications
    AppModule.DOCUMENTS -> strings.navDocuments
    AppModule.ACCOUNT_SYNC -> strings.navAccountSync
}
