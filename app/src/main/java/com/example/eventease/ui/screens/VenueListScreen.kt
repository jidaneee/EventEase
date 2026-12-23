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
import com.example.eventease.model.Venue
import com.example.eventease.ui.components.AppDestination
import com.example.eventease.ui.components.DeleteConfirmDialog
import com.example.eventease.ui.components.ErrorDialog
import com.example.eventease.ui.components.ModuleScaffold
import com.example.eventease.ui.components.SearchField

/** Module 2 — Menu (Read) and Delete. */
@Composable
fun VenueListScreen(
    repository: AppRepository,
    onNavigate: (AppDestination) -> Unit,
    onLogout: () -> Unit,
    onAddVenue: () -> Unit,
    onEditVenue: (Venue) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Venue?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val visibleVenues = repository.venues.filter { it.name.contains(query, ignoreCase = true) }

    ModuleScaffold(
        title = "Venue management",
        currentDestination = AppDestination.VENUES,
        onNavigate = onNavigate,
        onLogout = onLogout,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddVenue) { Icon(Icons.Filled.Add, contentDescription = "Add venue") }
        }
    ) { modifier ->
        Column(modifier) {
            SearchField(value = query, onValueChange = { query = it }, placeholder = "Search venues...")
            LazyColumn {
                items(visibleVenues, key = { it.id }) { venue ->
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(venue.name, style = MaterialTheme.typography.titleMedium)
                                Text("${venue.location} • ${venue.capacity} pax", style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { onEditVenue(venue) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                            IconButton(onClick = { pendingDelete = venue }) { Icon(Icons.Filled.Delete, contentDescription = "Delete") }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { venue ->
        DeleteConfirmDialog(
            itemName = venue.name,
            onConfirm = {
                val error = repository.deleteVenue(venue)
                if (error != null) errorMessage = error
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    ErrorDialog(message = errorMessage, onDismiss = { errorMessage = null })
}
