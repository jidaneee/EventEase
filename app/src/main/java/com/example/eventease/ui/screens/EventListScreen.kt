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
import com.example.eventease.ui.components.AppDestination
import com.example.eventease.ui.components.DeleteConfirmDialog
import com.example.eventease.ui.components.ModuleScaffold
import com.example.eventease.ui.components.SearchField

/** Module 1 — Menu (Read) and Delete. */
@Composable
fun EventListScreen(
    repository: AppRepository,
    onNavigate: (AppDestination) -> Unit,
    onLogout: () -> Unit,
    onAddEvent: () -> Unit,
    onEditEvent: (Event) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Event?>(null) }

    val visibleEvents = repository.events.filter { it.name.contains(query, ignoreCase = true) }

    ModuleScaffold(
        title = "Event management",
        currentDestination = AppDestination.EVENTS,
        onNavigate = onNavigate,
        onLogout = onLogout,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddEvent) {
                Icon(Icons.Filled.Add, contentDescription = "Add event")
            }
        }
    ) { modifier ->
        Column(modifier) {
            SearchField(value = query, onValueChange = { query = it }, placeholder = "Search events by name...")
            LazyColumn {
                items(visibleEvents, key = { it.id }) { event ->
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(event.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${event.date} • ${repository.venueName(event.venueId)} • ${repository.categoryName(event.categoryId)}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(event.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { onEditEvent(event) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                            IconButton(onClick = { pendingDelete = event }) { Icon(Icons.Filled.Delete, contentDescription = "Delete") }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { event ->
        DeleteConfirmDialog(
            itemName = event.name,
            onConfirm = { repository.deleteEvent(event); pendingDelete = null },
            onDismiss = { pendingDelete = null }
        )
    }
}
