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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.example.data.local.CongregationEntity
import com.example.data.local.MembershipEntity
import com.example.data.local.SupportRequestEntity
import com.example.domain.model.AppModule
import com.example.domain.model.AppRole
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.UserSession
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.ui.components.AccessDeniedCard
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnCrimsonContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CongregationsAdminScreen(
    session: UserSession,
    language: AppLanguage,
    strings: AppStrings,
    congregations: List<CongregationEntity>,
    activeCongregation: CongregationEntity?,
    memberships: List<MembershipEntity>,
    supportRequests: List<SupportRequestEntity>,
    onCreateCongregation: (String, String, String) -> Unit,
    onUpdateCongregationStatus: (CongregationEntity, String) -> Unit,
    onToggleModule: (CongregationEntity, String) -> Unit,
    onInviteUser: (String, String, AppRole) -> Unit,
    onResolveSupport: (SupportRequestEntity) -> Unit,
) {
    val canCentral = RolePermissionMatrix.hasPermission(session.activeRole, Permission.MANAGE_PLATFORM_CONGREGATIONS)
    val canLocal = RolePermissionMatrix.hasPermission(session.activeRole, Permission.MANAGE_LOCAL_USERS_ROLES)

    if (!canCentral && !canLocal) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            AccessDeniedCard(strings)
        }
        return
    }

    var showCreateCongDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        if (canCentral) {
            item {
                SectionHeader(
                    title = strings.centralAdminTitle,
                    subtitle = strings.centralAdminPrivacyRule,
                    action = {
                        Button(
                            onClick = { showCreateCongDialog = true },
                            modifier = Modifier.testTag("add_congregation_button"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.addCongregation)
                        }
                    },
                )
            }
            items(congregations, key = { it.id }) { cong ->
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cong.name, style = MaterialTheme.typography.titleMedium)
                            Text("${cong.code} • ${cong.city}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val (bg, fg, lbl) = when (cong.status) {
                            "active" -> Triple(EmeraldContainer, EmeraldAccent, strings.statusActive)
                            "suspended" -> Triple(AmberContainer, AmberWarning, strings.statusSuspended)
                            else -> Triple(CrimsonContainer, OnCrimsonContainer, strings.statusDisabled)
                        }
                        StatusPill(label = lbl, containerColor = bg, contentColor = fg)
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = cong.status == "active",
                            onClick = { onUpdateCongregationStatus(cong, "active") },
                            label = { Text(strings.statusActive) },
                        )
                        FilterChip(
                            selected = cong.status == "suspended",
                            onClick = { onUpdateCongregationStatus(cong, "suspended") },
                            label = { Text(strings.statusSuspended) },
                        )
                        FilterChip(
                            selected = cong.status == "disabled",
                            onClick = { onUpdateCongregationStatus(cong, "disabled") },
                            label = { Text(strings.statusDisabled) },
                        )
                    }
                }
            }

            item {
                SectionHeader(title = strings.supportRequestsTitle)
            }
            items(supportRequests, key = { it.id }) { ticket ->
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ticket.subject, style = MaterialTheme.typography.titleMedium)
                            Text(ticket.congregationCode, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (ticket.status == "open") {
                            OutlinedButton(onClick = { onResolveSupport(ticket) }) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(strings.confirm)
                            }
                        } else {
                            StatusPill(strings.decisionDone, EmeraldContainer, EmeraldAccent)
                        }
                    }
                }
            }
        }

        if (canLocal && activeCongregation != null) {
            item {
                SectionHeader(
                    title = "${strings.localAdminTitle} — ${activeCongregation.name}",
                    action = {
                        Button(
                            onClick = { showInviteDialog = true },
                            modifier = Modifier.testTag("invite_user_button"),
                        ) {
                            Icon(Icons.Outlined.PersonAdd, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.inviteUserTitle)
                        }
                    },
                )
            }
            item {
                EditorialCard {
                    Text(strings.toggleModulesTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    val enabledSet = activeCongregation.enabledModulesCsv.split(",").toSet()
                    listOf(
                        AppModule.COBE,
                        AppModule.VCM,
                        AppModule.SECRETARIAT,
                        AppModule.SERVICE,
                        AppModule.TERRITORIES,
                        AppModule.CALENDAR,
                        AppModule.TASKS,
                        AppModule.DOCUMENTS,
                    ).forEach { mod ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(moduleTitle(mod, strings), style = MaterialTheme.typography.bodyLarge)
                            Switch(
                                checked = enabledSet.contains(mod.key),
                                onCheckedChange = { onToggleModule(activeCongregation, mod.key) },
                            )
                        }
                    }
                }
            }
            items(memberships, key = { it.id }) { mem ->
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mem.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(mem.userEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(AppRole.fromId(mem.roleId).label(language), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        StatusPill(
                            label = mem.status.uppercase(),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCreateCongDialog) {
        var name by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateCongDialog = false },
            title = { Text(strings.addCongregation) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.congregationNameLabel) }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text(strings.congregationCityLabel) }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(strings.congregationAddressLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateCongregation(name, city, address)
                            showCreateCongDialog = false
                        }
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateCongDialog = false }) { Text(strings.cancel) }
            },
        )
    }

    if (showInviteDialog) {
        var fullName by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(AppRole.PUBLISHER) }
        var expanded by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text(strings.inviteUserTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nom complet") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(strings.emailLabel) }, singleLine = true)
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = role.label(language),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.selectRoleLabel) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            AppRole.entries.filter { !it.isPlatformScope }.forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r.label(language)) },
                                    onClick = {
                                        role = r
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (fullName.isNotBlank() && email.contains("@")) {
                            onInviteUser(fullName, email, role)
                            showInviteDialog = false
                        }
                    }
                ) { Text(strings.sendInvitation) }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) { Text(strings.cancel) }
            },
        )
    }
}
