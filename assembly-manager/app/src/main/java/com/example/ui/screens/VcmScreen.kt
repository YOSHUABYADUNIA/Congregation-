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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.VcmAssignmentEntity
import com.example.data.local.WeeklyProgramEntity
import com.example.domain.model.ParticipantSuggestion
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.UserSession
import com.example.i18n.AppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VcmScreen(
    session: UserSession,
    strings: AppStrings,
    programs: List<WeeklyProgramEntity>,
    assignments: List<VcmAssignmentEntity>,
    onSuggestParticipants: () -> List<ParticipantSuggestion>,
    onCreateProgram: (String, String, String, String, String) -> Unit,
    onSaveAssignment: (String, String, String, Int, String, String, String, Boolean) -> Unit,
    onValidateAssignment: (VcmAssignmentEntity) -> Unit,
    onExportPdf: (WeeklyProgramEntity) -> Unit,
    onShareWhatsapp: (WeeklyProgramEntity) -> Unit,
) {
    val canWrite = RolePermissionMatrix.hasPermission(session.activeRole, Permission.WRITE_VCM)
    val canExportDocs = RolePermissionMatrix.hasPermission(session.activeRole, Permission.EXPORT_DOCUMENTS)
    var showAddProgram by remember { mutableStateOf(false) }
    var addAssignmentForProgramId by remember { mutableStateOf<String?>(null) }
    var pendingSuggestionConfirm by remember { mutableStateOf<Pair<VcmAssignmentEntity?, Triple<String, String, String>>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            SectionHeader(
                title = strings.weeklyProgramsTitle,
                action = if (canWrite) {
                    {
                        Button(
                            onClick = { showAddProgram = true },
                            modifier = Modifier.testTag("add_vcm_program_button"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.addProgram)
                        }
                    }
                } else null,
            )
        }

        items(programs, key = { it.id }) { prog ->
            val progAssignments = assignments.filter { it.programId == prog.id }
            EditorialCard {
                Text(prog.weekLabel, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text("${prog.bibleReading} • ${strings.chairLabel}: ${prog.chairmanName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (canExportDocs) {
                        OutlinedButton(onClick = { onExportPdf(prog) }, modifier = Modifier.testTag("export_vcm_pdf_${prog.id}")) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.exportPdf)
                        }
                        OutlinedButton(onClick = { onShareWhatsapp(prog) }, modifier = Modifier.testTag("share_vcm_wa_${prog.id}")) {
                            Icon(Icons.Outlined.Share, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.shareWhatsapp)
                        }
                    }
                    if (canWrite) {
                        Button(onClick = { addAssignmentForProgramId = prog.id }) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.addAssignment)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                progAssignments.forEach { part ->
                    EditorialCard(
                        modifier = Modifier.padding(vertical = 4.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("[${part.section}] ${part.partTitle} (${part.durationMinutes} min)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    part.assigneeName +
                                        (if (part.assistantName.isNotBlank()) " + ${part.assistantName}" else "") +
                                        (if (part.substituteName.isNotBlank()) " • ${strings.substituteLabel}: ${part.substituteName}" else ""),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            StatusPill(
                                label = if (part.humanValidated) strings.validatedBadge else strings.pendingValidationBadge,
                                containerColor = if (part.humanValidated) EmeraldContainer else AmberContainer,
                                contentColor = if (part.humanValidated) EmeraldAccent else AmberWarning,
                            )
                        }
                        if (canWrite && !part.humanValidated) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    pendingSuggestionConfirm = part to Triple(part.partTitle, part.assigneeName, part.section)
                                }
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(strings.confirmHumanValidation)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddProgram) {
        var weekLabel by remember { mutableStateOf("") }
        var reading by remember { mutableStateOf("") }
        var chair by remember { mutableStateOf("") }
        var openP by remember { mutableStateOf("") }
        var closeP by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddProgram = false },
            title = { Text(strings.addProgram) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weekLabel, onValueChange = { weekLabel = it }, label = { Text("Semaine") }, singleLine = true)
                    OutlinedTextField(value = reading, onValueChange = { reading = it }, label = { Text("Lecture biblique") }, singleLine = true)
                    OutlinedTextField(value = chair, onValueChange = { chair = it }, label = { Text(strings.chairLabel) }, singleLine = true)
                    OutlinedTextField(value = openP, onValueChange = { openP = it }, label = { Text(strings.openingPrayerLabel) }, singleLine = true)
                    OutlinedTextField(value = closeP, onValueChange = { closeP = it }, label = { Text(strings.closingPrayerLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (weekLabel.isNotBlank()) {
                        onCreateProgram(weekLabel, reading, chair, openP, closeP)
                        showAddProgram = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddProgram = false }) { Text(strings.cancel) } },
        )
    }

    addAssignmentForProgramId?.let { progId ->
        var section by remember { mutableStateOf("Ministère") }
        var partTitle by remember { mutableStateOf("") }
        var duration by remember { mutableStateOf("5") }
        var assignee by remember { mutableStateOf("") }
        var assistant by remember { mutableStateOf("") }
        var substitute by remember { mutableStateOf("") }
        var suggestionNote by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { addAssignmentForProgramId = null },
            title = { Text(strings.addAssignment) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = section, onValueChange = { section = it }, label = { Text("Section") }, singleLine = true)
                    OutlinedTextField(value = partTitle, onValueChange = { partTitle = it }, label = { Text("Titre de la partie") }, singleLine = true)
                    OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Durée (min)") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = assignee,
                            onValueChange = { assignee = it },
                            label = { Text(strings.responsibleLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(onClick = {
                            val top = onSuggestParticipants().firstOrNull()
                            if (top != null) {
                                assignee = top.fullName
                                suggestionNote = top.reason
                            }
                        }) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                        }
                    }
                    if (suggestionNote != null) {
                        Text(suggestionNote!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    OutlinedTextField(value = assistant, onValueChange = { assistant = it }, label = { Text("Interlocuteur (facultatif)") }, singleLine = true)
                    OutlinedTextField(value = substitute, onValueChange = { substitute = it }, label = { Text(strings.substituteLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (partTitle.isNotBlank() && assignee.isNotBlank()) {
                        onSaveAssignment(progId, section, partTitle, duration.toIntOrNull() ?: 5, assignee, assistant, substitute, false)
                        addAssignmentForProgramId = null
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { addAssignmentForProgramId = null }) { Text(strings.cancel) } },
        )
    }

    pendingSuggestionConfirm?.let { (assignment, info) ->
        AlertDialog(
            onDismissRequest = { pendingSuggestionConfirm = null },
            title = { Text(strings.validateSuggestionTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.validateSuggestionBody)
                    Text("${info.first} → ${info.second}", style = MaterialTheme.typography.titleMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (assignment != null) onValidateAssignment(assignment)
                    pendingSuggestionConfirm = null
                }) { Text(strings.confirmHumanValidation) }
            },
            dismissButton = { TextButton(onClick = { pendingSuggestionConfirm = null }) { Text(strings.cancel) } },
        )
    }
}
