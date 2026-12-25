package com.example.eventease.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import com.example.eventease.model.Registration
import com.example.eventease.ui.components.AppDestination
import com.example.eventease.ui.components.DeleteConfirmDialog
import com.example.eventease.ui.components.ModuleScaffold
import com.example.eventease.ui.components.SearchField

/**
 * Module 3 — Menu (Read) and Delete.
 * One row per registration (participant + event pair) — this is what the
 * proposal's "registered events" wording actually describes, rather than a
 * flat participant master list.
 */
@Composable
fun ParticipantListScreen(
    repository: AppRepository,
    onNavigate: (AppDestination) -> Unit,
    onLogout: () -> Unit,
    onAddRegistration: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Registration?>(null) }

    val visibleRegistrations = repository.registrations.filter {
        repository.participantName(it.participantId).contains(query, ignoreCase = true)
    }

    ModuleScaffold(
        title = "Participant registration",
        currentDestination = AppDestination.PARTICIPANTS,
        onNavigate = onNavigate,
        onLogout = onLogout,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddRegistration) { Icon(Icons.Filled.Add, contentDescription = "Register participant") }
        }
    ) { modifier ->
        Column(modifier) {
            SearchField(value = query, onValueChange = { query = it }, placeholder = "Search participants...")
            LazyColumn {
                items(visibleRegistrations, key = { it.id }) { registration ->
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(repository.participantName(registration.participantId), style = MaterialTheme.typography.titleMedium)
                                Text(repository.participantEmail(registration.participantId), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${repository.eventName(registration.eventId)} • ${registration.status}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(onClick = { repository.setCheckedIn(registration, !registration.checkedIn) }) {
                                Icon(
                                    if (registration.checkedIn) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                    contentDescription = if (registration.checkedIn) "Undo check-in" else "Check in"
                                )
                            }
                            IconButton(onClick = { pendingDelete = registration }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { registration ->
        DeleteConfirmDialog(
            itemName = "${repository.participantName(registration.participantId)} — ${repository.eventName(registration.eventId)}",
            onConfirm = { repository.deleteRegistration(registration); pendingDelete = null },
            onDismiss = { pendingDelete = null }
        )
    }
}
