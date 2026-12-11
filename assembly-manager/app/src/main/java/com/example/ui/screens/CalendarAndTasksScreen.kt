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
import androidx.compose.material.icons.outlined.CalendarMonth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CalendarEventEntity
import com.example.data.local.TaskEntity
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.domain.model.UserSession
import com.example.i18n.AppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.util.DateUtils
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnCrimsonContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarAndTasksScreen(
    initialTab: Int,
    session: UserSession,
    strings: AppStrings,
    events: List<CalendarEventEntity>,
    tasks: List<TaskEntity>,
    onAddEvent: (String, String, String, String, String) -> Unit,
    onAddTask: (String, String, String, String, String) -> Unit,
    onUpdateTaskStatus: (TaskEntity, String) -> Unit,
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var calendarScale by remember { mutableStateOf("month") } // day, week, month
    val canWriteCal = RolePermissionMatrix.hasPermission(session.activeRole, Permission.WRITE_CALENDAR)
    val canManageTasks = RolePermissionMatrix.hasPermission(session.activeRole, Permission.MANAGE_TASKS)

    var showAddEvent by remember { mutableStateOf(false) }
    var showAddTask by remember { mutableStateOf(false) }

    val visibleEvents = remember(events, calendarScale) {
        when (calendarScale) {
            "day" -> events.take(2)
            "week" -> events.take(4)
            else -> events
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.navCalendar) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.navTasks) })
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
                        title = strings.navCalendar,
                        action = if (canWriteCal) {
                            {
                                Button(onClick = { showAddEvent = true }, modifier = Modifier.testTag("add_event_button")) {
                                    Icon(Icons.Outlined.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Événement")
                                }
                            }
                        } else null,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = calendarScale == "day", onClick = { calendarScale = "day" }, label = { Text(strings.dayView) })
                        FilterChip(selected = calendarScale == "week", onClick = { calendarScale = "week" }, label = { Text(strings.weekView) })
                        FilterChip(selected = calendarScale == "month", onClick = { calendarScale = "month" }, label = { Text(strings.monthView) })
                    }
                }
                if (visibleEvents.isEmpty()) {
                    item { EmptyStateView(Icons.Outlined.CalendarMonth, strings.emptyListMessage) }
                } else {
                    items(visibleEvents, key = { it.id }) { ev ->
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${ev.dateIso} • ${ev.timeLabel} • ${ev.location}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(ev.category.uppercase(), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            } else {
                item {
                    SectionHeader(
                        title = strings.navTasks,
                        action = if (canManageTasks) {
                            {
                                Button(onClick = { showAddTask = true }, modifier = Modifier.testTag("add_task_button")) {
                                    Icon(Icons.Outlined.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.addTask)
                                }
                            }
                        } else null,
                    )
                }
                items(tasks, key = { it.id }) { task ->
                    EditorialCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(task.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            val (bg, fg, lbl) = when (task.priority) {
                                "high" -> Triple(CrimsonContainer, OnCrimsonContainer, strings.priorityHigh)
                                "medium" -> Triple(AmberContainer, AmberWarning, strings.priorityMedium)
                                else -> Triple(EmeraldContainer, EmeraldAccent, strings.priorityLow)
                            }
                            StatusPill(lbl, bg, fg)
                        }
                        if (task.description.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(task.description, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${strings.responsibleLabel}: ${task.assigneeName} • ${strings.dueDateLabel}: ${task.dueDate}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = task.status == "todo", onClick = { if (canManageTasks) onUpdateTaskStatus(task, "todo") }, label = { Text(strings.taskTodo) })
                            FilterChip(selected = task.status == "in_progress", onClick = { if (canManageTasks) onUpdateTaskStatus(task, "in_progress") }, label = { Text(strings.taskInProgress) })
                            FilterChip(selected = task.status == "done", onClick = { if (canManageTasks) onUpdateTaskStatus(task, "done") }, label = { Text(strings.taskDone) })
                            FilterChip(selected = task.status == "suspended", onClick = { if (canManageTasks) onUpdateTaskStatus(task, "suspended") }, label = { Text(strings.taskSuspended) })
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAddEvent) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("meeting") }
        var date by remember { mutableStateOf(DateUtils.todayIso()) }
        var time by remember { mutableStateOf("18:30") }
        var location by remember { mutableStateOf("Salle du Royaume") }
        AlertDialog(
            onDismissRequest = { showAddEvent = false },
            title = { Text(strings.navCalendar) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("meeting", "vcm", "public_talk", "group_visit").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Heure") }, singleLine = true)
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Lieu") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAddEvent(title, category, date, time, location)
                        showAddEvent = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddEvent = false }) { Text(strings.cancel) } },
        )
    }

    if (showAddTask) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var assignee by remember { mutableStateOf("") }
        var due by remember { mutableStateOf(DateUtils.isoDaysFromNow(7)) }
        var priority by remember { mutableStateOf("medium") }
        AlertDialog(
            onDismissRequest = { showAddTask = false },
            title = { Text(strings.addTask) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
                    OutlinedTextField(value = assignee, onValueChange = { assignee = it }, label = { Text(strings.responsibleLabel) }, singleLine = true)
                    OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text(strings.dueDateLabel) }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = priority == "high", onClick = { priority = "high" }, label = { Text(strings.priorityHigh) })
                        FilterChip(selected = priority == "medium", onClick = { priority = "medium" }, label = { Text(strings.priorityMedium) })
                        FilterChip(selected = priority == "low", onClick = { priority = "low" }, label = { Text(strings.priorityLow) })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && assignee.isNotBlank()) {
                        onAddTask(title, desc, assignee, due, priority)
                        showAddTask = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddTask = false }) { Text(strings.cancel) } },
        )
    }
}
