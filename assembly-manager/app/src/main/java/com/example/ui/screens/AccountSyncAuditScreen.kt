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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AuditLogEntity
import com.example.data.local.DocumentEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.NotificationPreferences
import com.example.data.local.SyncOperationEntity
import com.example.domain.model.AppRole
import com.example.domain.model.AuthMode
import com.example.domain.model.SyncSummary
import com.example.domain.model.UserSession
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SyncAndDemoBanner
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer

@Composable
fun NotificationsScreen(
    strings: AppStrings,
    notifications: List<NotificationEntity>,
    prefs: NotificationPreferences,
    onMarkRead: (String) -> Unit,
    onUpdatePrefs: (NotificationPreferences) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item { SectionHeader(title = strings.navNotifications) }
        items(notifications, key = { it.id }) { notif ->
            EditorialCard(onClick = { onMarkRead(notif.id) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Notifications, contentDescription = null)
                        Column {
                            Text(notif.title, style = MaterialTheme.typography.titleMedium)
                            Text(notif.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (!notif.isRead) {
                        StatusPill("NEW", EmeraldContainer, EmeraldAccent)
                    }
                }
            }
        }
        item {
            SectionHeader(title = strings.notificationPrefsTitle)
            EditorialCard {
                PrefSwitchRow("Attributions VCM", prefs.assignments) { onUpdatePrefs(prefs.copy(assignments = it)) }
                PrefSwitchRow("Échéances tâches", prefs.deadlines) { onUpdatePrefs(prefs.copy(deadlines = it)) }
                PrefSwitchRow("Rapports mensuels", prefs.reports) { onUpdatePrefs(prefs.copy(reports = it)) }
                PrefSwitchRow("Réunions", prefs.meetings) { onUpdatePrefs(prefs.copy(meetings = it)) }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun PrefSwitchRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
fun DocumentsScreen(
    strings: AppStrings,
    documents: List<DocumentEntity>,
    onExportReportsCsv: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            SectionHeader(
                title = strings.navDocuments,
                action = {
                    OutlinedButton(onClick = onExportReportsCsv) {
                        Text(strings.exportExcelCsv)
                    }
                },
            )
        }
        items(documents, key = { it.id }) { doc ->
            EditorialCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Description, contentDescription = null)
                        Column {
                            Text(doc.title, style = MaterialTheme.typography.titleMedium)
                            Text("${doc.category} • ${doc.format}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (doc.isConfidential) {
                        StatusPill("CONFIDENTIEL", AmberContainer, AmberWarning)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountSyncAuditScreen(
    session: UserSession,
    language: AppLanguage,
    strings: AppStrings,
    syncSummary: SyncSummary,
    syncOps: List<SyncOperationEntity>,
    auditLogs: List<AuditLogEntity>,
    onLanguageChange: (AppLanguage) -> Unit,
    onSwitchDemoRole: (AppRole) -> Unit,
    onTriggerSync: () -> Unit,
    onSignOut: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item { SyncAndDemoBanner(syncSummary = syncSummary, strings = strings) }

        item {
            EditorialCard {
                Text(session.fullName, style = MaterialTheme.typography.titleLarge)
                Text(session.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text("${strings.activeRoleLabel}: ${session.activeRole.label(language)}", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(12.dp))
                Text(strings.languageTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.displayName) },
                        )
                    }
                }
                if (session.authMode == AuthMode.DEMO) {
                    Spacer(Modifier.height(12.dp))
                    Text("${strings.demoSectionTitle} (${strings.selectRoleLabel})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppRole.entries.forEach { r ->
                            FilterChip(
                                selected = session.activeRole == r,
                                onClick = { onSwitchDemoRole(r) },
                                label = { Text(r.label(language)) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOutButton)
                }
            }
        }

        item {
            SectionHeader(
                title = strings.syncQueueTitle,
                action = {
                    OutlinedButton(onClick = onTriggerSync, modifier = Modifier.testTag("manual_sync_button")) {
                        Icon(Icons.Outlined.Sync, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.retrySync)
                    }
                },
            )
        }
        items(syncOps.take(15), key = { it.id }) { op ->
            EditorialCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${op.operation} • ${op.entityType}", style = MaterialTheme.typography.titleMedium)
                        Text(op.entityId, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!op.errorMessage.isNullOrBlank()) {
                            Text(op.errorMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    StatusPill(op.status, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            SectionHeader(title = strings.auditLogsTitle)
        }
        items(auditLogs.take(20), key = { it.id }) { log ->
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.action, style = MaterialTheme.typography.titleMedium)
                        Text("${log.actorName} (${log.actorRole}) • ${log.entityType}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!log.justification.isNullOrBlank()) {
                            Text(log.justification, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
