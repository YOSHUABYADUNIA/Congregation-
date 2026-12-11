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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.PublisherEntity
import com.example.data.local.ServiceReportEntity
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.UserSession
import com.example.i18n.AppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.util.DateUtils
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnCrimsonContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecretariatScreen(
    session: UserSession,
    strings: AppStrings,
    publishers: List<PublisherEntity>,
    reports: List<ServiceReportEntity>,
    onAddPublisher: (String, String, String, String, String) -> Unit,
    onSaveReport: (PublisherEntity, String, Boolean, Double?, Int, String) -> Unit,
    onLockMonth: (String) -> Unit,
    onReopenMonth: (String, String) -> Unit,
    onExportS21Pdf: (PublisherEntity) -> Unit,
    onExportCsv: () -> Unit,
) {
    val canWritePublishers = RolePermissionMatrix.hasPermission(session.activeRole, Permission.WRITE_PUBLISHERS)
    val canLock = RolePermissionMatrix.hasPermission(session.activeRole, Permission.LOCK_MONTHLY_REPORTS)
    val canReopen = RolePermissionMatrix.hasPermission(session.activeRole, Permission.REOPEN_LOCKED_REPORTS)
    val canExport = RolePermissionMatrix.hasPermission(session.activeRole, Permission.EXPORT_DOCUMENTS)

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val availableMonths = remember(reports) {
        reports.map { it.reportMonth }.distinct().sortedDescending()
    }
    var activeMonth by remember { mutableStateOf(availableMonths.firstOrNull() ?: DateUtils.currentMonth()) }
    var showAddPublisher by remember { mutableStateOf(false) }
    var reportTargetPublisher by remember { mutableStateOf<PublisherEntity?>(null) }
    var showReopenDialog by remember { mutableStateOf(false) }

    val filteredPublishers = remember(publishers, searchQuery) {
        publishers.filter { it.fullName.contains(searchQuery, ignoreCase = true) }
    }
    val monthReports = remember(reports, activeMonth) {
        reports.filter { it.reportMonth == activeMonth }
    }
    val isMonthLocked = monthReports.any { it.isLocked }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.publishersTab) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.reportsTab) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(strings.pioneersTab) })
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            when (selectedTab) {
                0 -> {
                    item {
                        SectionHeader(
                            title = "${strings.publishersTab} (${filteredPublishers.size})",
                            action = if (canWritePublishers) {
                                {
                                    Button(
                                        onClick = { showAddPublisher = true },
                                        modifier = Modifier.testTag("add_publisher_button"),
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.addPublisher)
                                    }
                                }
                            } else null,
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text(strings.searchPlaceholder) },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("publisher_search_input"),
                        )
                    }
                    items(filteredPublishers, key = { it.id }) { pub ->
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pub.fullName, style = MaterialTheme.typography.titleMedium)
                                    Text("${pub.serviceStatus} • ${pub.privilege}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(
                                    label = pub.gender,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { reportTargetPublisher = pub }) {
                                    Text(strings.recordReport)
                                }
                                if (canExport) {
                                    OutlinedButton(onClick = { onExportS21Pdf(pub) }) {
                                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.exportS21Pdf)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        SectionHeader(
                            title = "${strings.reportsTab} ($activeMonth)",
                            action = if (canExport) {
                                {
                                    OutlinedButton(onClick = onExportCsv, modifier = Modifier.testTag("export_csv_button")) {
                                        Icon(Icons.Outlined.TableChart, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.exportExcelCsv)
                                    }
                                }
                            } else null,
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (DateUtils.recentMonths() + availableMonths).distinct().sortedDescending().forEach { m ->
                                FilterChip(
                                    selected = activeMonth == m,
                                    onClick = { activeMonth = m },
                                    label = { Text(m) },
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (canLock && !isMonthLocked && monthReports.isNotEmpty()) {
                                Button(onClick = { onLockMonth(activeMonth) }, modifier = Modifier.testTag("lock_month_button")) {
                                    Icon(Icons.Outlined.Lock, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.closeMonth)
                                }
                            }
                            if (canReopen && isMonthLocked) {
                                OutlinedButton(onClick = { showReopenDialog = true }, modifier = Modifier.testTag("reopen_month_button")) {
                                    Icon(Icons.Outlined.LockOpen, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.reopenMonth)
                                }
                            }
                        }
                    }

                    items(monthReports, key = { it.id }) { rep ->
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rep.publisherName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${strings.hoursLabel}: ${rep.hours ?: "-"} • ${strings.bibleStudiesLabel}: ${rep.bibleStudies}",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    if (!rep.reopenJustification.isNullOrBlank()) {
                                        Text("Audit: ${rep.reopenJustification}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                                StatusPill(
                                    label = if (rep.isLocked) strings.lockedBadge else if (rep.participated) "OK" else "-",
                                    containerColor = if (rep.isLocked) CrimsonContainer else EmeraldContainer,
                                    contentColor = if (rep.isLocked) OnCrimsonContainer else EmeraldAccent,
                                )
                            }
                        }
                    }
                }

                else -> {
                    item { SectionHeader(title = strings.pioneersTab) }
                    val pioneers = publishers.filter { it.serviceStatus.contains("pioneer") }
                    items(pioneers, key = { "pio_${it.id}" }) { pio ->
                        val totalHours = reports.filter { it.publisherId == pio.id }.sumOf { it.hours ?: 0.0 }
                        EditorialCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(pio.fullName, style = MaterialTheme.typography.titleMedium)
                                    Text(pio.serviceStatus, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill("${totalHours} h", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAddPublisher) {
        var name by remember { mutableStateOf("") }
        var gender by remember { mutableStateOf("M") }
        var status by remember { mutableStateOf("publisher") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddPublisher = false },
            title = { Text(strings.addPublisher) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom complet") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = gender == "M", onClick = { gender = "M" }, label = { Text("M") })
                        FilterChip(selected = gender == "F", onClick = { gender = "F" }, label = { Text("F") })
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = status == "publisher", onClick = { status = "publisher" }, label = { Text("Proclamateur") })
                        FilterChip(selected = status == "auxiliary_pioneer", onClick = { status = "auxiliary_pioneer" }, label = { Text("Pion. aux.") })
                        FilterChip(selected = status == "regular_pioneer", onClick = { status = "regular_pioneer" }, label = { Text("Pion. perm.") })
                    }
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddPublisher(name, gender, status, "none", phone)
                        showAddPublisher = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddPublisher = false }) { Text(strings.cancel) } },
        )
    }

    reportTargetPublisher?.let { pub ->
        var participated by remember { mutableStateOf(true) }
        var hoursText by remember { mutableStateOf(if (pub.serviceStatus.contains("pioneer")) "50" else "") }
        var studiesText by remember { mutableStateOf("1") }
        var remarks by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTargetPublisher = null },
            title = { Text("${strings.recordReport} — ${pub.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = participated, onCheckedChange = { participated = it })
                        Text(strings.participatedLabel)
                    }
                    OutlinedTextField(value = hoursText, onValueChange = { hoursText = it }, label = { Text(strings.hoursLabel) }, singleLine = true)
                    OutlinedTextField(value = studiesText, onValueChange = { studiesText = it }, label = { Text(strings.bibleStudiesLabel) }, singleLine = true)
                    OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Remarques") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveReport(pub, activeMonth, participated, hoursText.toDoubleOrNull(), studiesText.toIntOrNull() ?: 0, remarks)
                    reportTargetPublisher = null
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { reportTargetPublisher = null }) { Text(strings.cancel) } },
        )
    }

    if (showReopenDialog) {
        var justification by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReopenDialog = false },
            title = { Text(strings.reopenJustificationTitle) },
            text = {
                OutlinedTextField(
                    value = justification,
                    onValueChange = { justification = it },
                    label = { Text(strings.justificationLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (justification.trim().length >= 6) {
                        onReopenMonth(activeMonth, justification)
                        showReopenDialog = false
                    }
                }) { Text(strings.confirm) }
            },
            dismissButton = { TextButton(onClick = { showReopenDialog = false }) { Text(strings.cancel) } },
        )
    }
}
