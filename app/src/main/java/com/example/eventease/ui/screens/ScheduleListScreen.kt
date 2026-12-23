package com.example.eventease.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventease.data.AppRepository
import com.example.eventease.model.Event
import com.example.eventease.model.EventSchedule
import com.example.eventease.ui.components.AppDestination
import com.example.eventease.ui.components.DeleteConfirmDialog
import com.example.eventease.ui.components.FormDropdownField
import com.example.eventease.ui.components.ModuleScaffold

/**
 * Module 4 — Menu (Read) and Delete.
 * Activities are viewed per selected event, so the screen stays usable
 * even for events with many activities.
 */
@Composable
fun ScheduleListScreen(
    repository: AppRepository,
    onNavigate: (AppDestination) -> Unit,
    onLogout: () -> Unit,
    onAddActivity: (Event) -> Unit,
    onEditActivity: (Event, EventSchedule) -> Unit
) {
    var selectedEvent by remember { mutableStateOf(repository.events.firstOrNull()) }
    var pendingDelete by remember { mutableStateOf<EventSchedule?>(null) }

    val activities = selectedEvent?.let { repository.scheduleForEvent(it.id) } ?: emptyList()

    ModuleScaffold(
        title = "Event schedule",
        currentDestination = AppDestination.SCHEDULE,
        onNavigate = onNavigate,
        onLogout = onLogout,
        floatingActionButton = {
            selectedEvent?.let { event ->
                FloatingActionButton(onClick = { onAddActivity(event) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add activity")
                }
            }
        }
    ) { modifier ->
        Column(modifier) {
            FormDropdownField<Event>(
                label = "Event",
                options = repository.events,
                selected = selectedEvent,
                optionLabel = { it.name },
                onSelected = { selectedEvent = it },
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn {
                items(activities, key = { it.id }) { activity ->
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(activity.activityName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${activity.activityDate} • ${activity.startTime} - ${activity.endTime}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            IconButton(onClick = { selectedEvent?.let { onEditActivity(it, activity) } }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { pendingDelete = activity }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { activity ->
        DeleteConfirmDialog(
            itemName = activity.activityName,
            onConfirm = { repository.deleteSchedule(activity); pendingDelete = null },
            onDismiss = { pendingDelete = null }
        )
    }
}
