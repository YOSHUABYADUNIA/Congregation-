package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ServiceGroupEntity
import com.example.data.local.TerritoryEntity
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.UserSession
import com.example.i18n.AppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.util.DateUtils
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceAndTerritoriesScreen(
    initialTab: Int,
    session: UserSession,
    strings: AppStrings,
    groups: List<ServiceGroupEntity>,
    territories: List<TerritoryEntity>,
    onAddGroup: (String, String, String, String, String) -> Unit,
    onAddTerritory: (String, String, Double, Double) -> Unit,
    onAssignTerritory: (TerritoryEntity, String) -> Unit,
    onReturnTerritory: (TerritoryEntity) -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val canManageGroups = RolePermissionMatrix.hasPermission(session.activeRole, Permission.MANAGE_SERVICE_GROUPS)
    val canManageTerritories = RolePermissionMatrix.hasPermission(session.activeRole, Permission.MANAGE_TERRITORIES)

    var showAddGroup by remember { mutableStateOf(false) }
    var showAddTerritory by remember { mutableStateOf(false) }
    var assignTarget by remember { mutableStateOf<TerritoryEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.serviceGroupsTab) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.territoriesTab) })
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            if (selectedTab == 0) {
                item {
                    SectionHeader(
                        title = strings.serviceGroupsTab,
                        action = if (canManageGroups) {
                            {
                                Button(onClick = { showAddGroup = true }, modifier = Modifier.testTag("add_group_button")) {
                                    Icon(Icons.Outlined.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.addGroup)
                                }
                            }
                        } else null,
                    )
                }
                items(groups, key = { it.id }) { grp ->
                    EditorialCard {
                        Text(grp.name, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("Surveillant : ${grp.overseerName} • Adjoint : ${grp.assistantName}", style = MaterialTheme.typography.bodyMedium)
                        Text("Lieu : ${grp.meetingLocation} • Visite : ${grp.nextVisitDate}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                item {
                    SectionHeader(
                        title = strings.territoriesTab,
                        subtitle = strings.territoryPiiNotice,
                        action = if (canManageTerritories) {
                            {
                                Button(onClick = { showAddTerritory = true }, modifier = Modifier.testTag("add_territory_button")) {
                                    Icon(Icons.Outlined.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.addTerritory)
                                }
                            }
                        } else null,
                    )
                }

                // Interactive Schematic Map Canvas (Zero PII)
                item {
                    EditorialCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.territoryMapTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val gridColor = Color(0xFF94A3B8).copy(alpha = 0.35f)
                                val stepX = size.width / 6f
                                val stepY = size.height / 4f
                                for (i in 1..5) {
                                    drawLine(gridColor, Offset(stepX * i, 0f), Offset(stepX * i, size.height), strokeWidth = 1.5f)
                                }
                                for (j in 1..3) {
                                    drawLine(gridColor, Offset(0f, stepY * j), Offset(size.width, stepY * j), strokeWidth = 1.5f)
                                }
                                territories.forEachIndexed { idx, t ->
                                    val cx = ((idx + 1) * size.width / (territories.size + 1)).coerceIn(24f, size.width - 24f)
                                    val cy = if (idx % 2 == 0) size.height * 0.38f else size.height * 0.65f
                                    val color = when (t.status) {
                                        "available" -> Color(0xFF1B7A57)
                                        "assigned" -> Color(0xFFB47B2B)
                                        else -> Color(0xFF162A45)
                                    }
                                    drawCircle(color = color.copy(alpha = 0.22f), radius = 26f, center = Offset(cx, cy))
                                    drawCircle(color = color, radius = 10f, center = Offset(cx, cy))
                                    if (idx > 0) {
                                        val prevX = (idx * size.width / (territories.size + 1)).coerceIn(24f, size.width - 24f)
                                        val prevY = if ((idx - 1) % 2 == 0) size.height * 0.38f else size.height * 0.65f
                                        drawLine(
                                            color = Color(0xFF64748B),
                                            start = Offset(prevX, prevY),
                                            end = Offset(cx, cy),
                                            strokeWidth = 2f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(territories, key = { it.id }) { ter ->
                    EditorialCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ter.territoryCode} — ${ter.description}", style = MaterialTheme.typography.titleMedium)
                                if (!ter.assignedToName.isNullOrBlank()) {
                                    Text("${strings.responsibleLabel}: ${ter.assignedToName} (${ter.assignedDate ?: ""})", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            val (bg, fg, lbl) = when (ter.status) {
                                "available" -> Triple(EmeraldContainer, EmeraldAccent, strings.statusAvailable)
                                "assigned" -> Triple(AmberContainer, AmberWarning, strings.statusAssigned)
                                else -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, strings.statusCompleted)
                            }
                            StatusPill(lbl, bg, fg)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (ter.coveragePercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                val osmUrl = "https://www.openstreetmap.org/?mlat=${ter.centerLat}&mlon=${ter.centerLng}#map=16/${ter.centerLat}/${ter.centerLng}"
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(osmUrl)))
                            }) {
                                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(strings.openInOsm)
                            }
                            if (canManageTerritories && ter.status != "assigned") {
                                Button(onClick = { assignTarget = ter }) { Text(strings.assignTerritory) }
                            }
                            if (canManageTerritories && ter.status == "assigned") {
                                OutlinedButton(onClick = { onReturnTerritory(ter) }) { Text(strings.returnTerritory) }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAddGroup) {
        var name by remember { mutableStateOf("") }
        var overseer by remember { mutableStateOf("") }
        var assistant by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        var visitDate by remember { mutableStateOf(DateUtils.isoDaysFromNow(14)) }
        AlertDialog(
            onDismissRequest = { showAddGroup = false },
            title = { Text(strings.addGroup) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom du groupe") }, singleLine = true)
                    OutlinedTextField(value = overseer, onValueChange = { overseer = it }, label = { Text("Surveillant") }, singleLine = true)
                    OutlinedTextField(value = assistant, onValueChange = { assistant = it }, label = { Text("Adjoint") }, singleLine = true)
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Lieu") }, singleLine = true)
                    OutlinedTextField(value = visitDate, onValueChange = { visitDate = it }, label = { Text("Prochaine visite") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && overseer.isNotBlank()) {
                        onAddGroup(name, overseer, assistant, location, visitDate)
                        showAddGroup = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddGroup = false }) { Text(strings.cancel) } },
        )
    }

    if (showAddTerritory) {
        var code by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var lat by remember { mutableStateOf("-4.315") }
        var lng by remember { mutableStateOf("15.308") }
        AlertDialog(
            onDismissRequest = { showAddTerritory = false },
            title = { Text(strings.addTerritory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (ex: T-104)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description secteur") }, singleLine = true)
                    OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Latitude") }, singleLine = true)
                    OutlinedTextField(value = lng, onValueChange = { lng = it }, label = { Text("Longitude") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (code.isNotBlank() && desc.isNotBlank()) {
                        onAddTerritory(code, desc, lat.toDoubleOrNull() ?: 0.0, lng.toDoubleOrNull() ?: 0.0)
                        showAddTerritory = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddTerritory = false }) { Text(strings.cancel) } },
        )
    }

    assignTarget?.let { ter ->
        var assignee by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { assignTarget = null },
            title = { Text("${strings.assignTerritory} — ${ter.territoryCode}") },
            text = {
                OutlinedTextField(value = assignee, onValueChange = { assignee = it }, label = { Text(strings.responsibleLabel) }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = {
                    if (assignee.isNotBlank()) {
                        onAssignTerritory(ter, assignee)
                        assignTarget = null
                    }
                }) { Text(strings.confirm) }
            },
            dismissButton = { TextButton(onClick = { assignTarget = null }) { Text(strings.cancel) } },
        )
    }
}
