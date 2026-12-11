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
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CobeAgendaEntity
import com.example.data.local.CobeDecisionEntity
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.UserSession
import com.example.i18n.AppStrings
import com.example.ui.components.AccessDeniedCard
import com.example.ui.components.ConfidentialBanner
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.util.DateUtils
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CobeScreen(
    session: UserSession,
    strings: AppStrings,
    agendas: List<CobeAgendaEntity>,
    decisions: List<CobeDecisionEntity>,
    onSaveAgenda: (String, String, String, String, String, String, String, String) -> Unit,
    onSaveDecision: (String, String, String) -> Unit,
    onUpdateDecisionStatus: (CobeDecisionEntity, String) -> Unit,
) {
    if (!RolePermissionMatrix.hasPermission(session.activeRole, Permission.VIEW_COBE_CONFIDENTIAL)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            AccessDeniedCard(strings)
        }
        return
    }

    val canWrite = RolePermissionMatrix.hasPermission(session.activeRole, Permission.WRITE_COBE_CONFIDENTIAL)
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddAgenda by remember { mutableStateOf(false) }
    var showAddDecision by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            ConfidentialBanner(text = strings.confidentialBanner)
        }
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.agendasTab) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.decisionsTab) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(strings.meetingsTalksTab) })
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
                            title = strings.agendasTab,
                            action = if (canWrite) {
                                {
                                    Button(
                                        onClick = { showAddAgenda = true },
                                        modifier = Modifier.testTag("add_cobe_agenda_button"),
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.addAgenda)
                                    }
                                }
                            } else null,
                        )
                    }
                    if (agendas.isEmpty()) {
                        item { EmptyStateView(Icons.AutoMirrored.Outlined.EventNote, strings.emptyListMessage) }
                    } else {
                        items(agendas, key = { it.id }) { agenda ->
                            EditorialCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(agenda.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    StatusPill(agenda.meetingDate, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(agenda.topics, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        SectionHeader(
                            title = strings.decisionsTab,
                            action = if (canWrite) {
                                {
                                    Button(
                                        onClick = { showAddDecision = true },
                                        modifier = Modifier.testTag("add_cobe_decision_button"),
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.addDecision)
                                    }
                                }
                            } else null,
                        )
                    }
                    items(decisions, key = { it.id }) { dec ->
                        EditorialCard {
                            Text(dec.summary, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${strings.responsibleLabel}: ${dec.responsibleName} • ${strings.dueDateLabel}: ${dec.dueDate}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = dec.status == "todo",
                                    onClick = { if (canWrite) onUpdateDecisionStatus(dec, "todo") },
                                    label = { Text(strings.decisionTodo) },
                                )
                                FilterChip(
                                    selected = dec.status == "in_progress",
                                    onClick = { if (canWrite) onUpdateDecisionStatus(dec, "in_progress") },
                                    label = { Text(strings.decisionInProgress) },
                                )
                                FilterChip(
                                    selected = dec.status == "done",
                                    onClick = { if (canWrite) onUpdateDecisionStatus(dec, "done") },
                                    label = { Text(strings.decisionDone) },
                                )
                            }
                        }
                    }
                }
                else -> {
                    item {
                        SectionHeader(title = strings.meetingsTalksTab)
                    }
                    items(agendas, key = { "talk_${it.id}" }) { agenda ->
                        EditorialCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(agenda.meetingDate, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                StatusPill(strings.publicTalkLabel, EmeraldContainer, EmeraldAccent)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("${strings.publicTalkLabel}: ${agenda.publicTalkTitle.ifBlank { "-" }}", style = MaterialTheme.typography.titleMedium)
                            Text("${strings.visitingSpeakerLabel}: ${agenda.visitingSpeaker.ifBlank { "-" }}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                            Text("${strings.chairLabel}: ${agenda.chairPerson}", style = MaterialTheme.typography.bodyMedium)
                            Text("${strings.openingPrayerLabel}: ${agenda.openingPrayer} • ${strings.closingPrayerLabel}: ${agenda.closingPrayer}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAddAgenda) {
        var title by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(DateUtils.todayIso()) }
        var topics by remember { mutableStateOf("") }
        var chair by remember { mutableStateOf("") }
        var openPrayer by remember { mutableStateOf("") }
        var closePrayer by remember { mutableStateOf("") }
        var speaker by remember { mutableStateOf("") }
        var talk by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAgenda = false },
            title = { Text(strings.addAgenda) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre") }, singleLine = true)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true)
                    OutlinedTextField(value = topics, onValueChange = { topics = it }, label = { Text("Sujets à examiner") }, minLines = 2)
                    OutlinedTextField(value = chair, onValueChange = { chair = it }, label = { Text(strings.chairLabel) }, singleLine = true)
                    OutlinedTextField(value = openPrayer, onValueChange = { openPrayer = it }, label = { Text(strings.openingPrayerLabel) }, singleLine = true)
                    OutlinedTextField(value = closePrayer, onValueChange = { closePrayer = it }, label = { Text(strings.closingPrayerLabel) }, singleLine = true)
                    OutlinedTextField(value = speaker, onValueChange = { speaker = it }, label = { Text(strings.visitingSpeakerLabel) }, singleLine = true)
                    OutlinedTextField(value = talk, onValueChange = { talk = it }, label = { Text(strings.publicTalkLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveAgenda(title, date, topics, chair, openPrayer, closePrayer, speaker, talk)
                        showAddAgenda = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddAgenda = false }) { Text(strings.cancel) } },
        )
    }

    if (showAddDecision) {
        var summary by remember { mutableStateOf("") }
        var responsible by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf(DateUtils.isoDaysFromNow(14)) }
        AlertDialog(
            onDismissRequest = { showAddDecision = false },
            title = { Text(strings.addDecision) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Décision") }, minLines = 2)
                    OutlinedTextField(value = responsible, onValueChange = { responsible = it }, label = { Text(strings.responsibleLabel) }, singleLine = true)
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text(strings.dueDateLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (summary.isNotBlank() && responsible.isNotBlank()) {
                        onSaveDecision(summary, responsible, dueDate)
                        showAddDecision = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddDecision = false }) { Text(strings.cancel) } },
        )
    }
}
