package com.example.eventease.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventease.data.AppRepository
import com.example.eventease.ui.components.AppDestination
import com.example.eventease.ui.components.ModuleScaffold

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(6.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.secondary)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Landing screen after login — a quick-glance summary of the system. */
@Composable
fun DashboardScreen(
    repository: AppRepository,
    onNavigate: (AppDestination) -> Unit,
    onLogout: () -> Unit
) {
    ModuleScaffold(
        title = "EventEase",
        currentDestination = AppDestination.DASHBOARD,
        onNavigate = onNavigate,
        onLogout = onLogout
    ) { modifier ->
        Column(modifier.padding(16.dp)) {
            Text("Welcome back, Organizer", style = MaterialTheme.typography.titleMedium)
            Text(
                "Here is what is happening with your events.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(Modifier.fillMaxWidth()) {
                StatCard("Total events", repository.events.size.toString(), Modifier.weight(1f))
                StatCard("Total venues", repository.venues.size.toString(), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth()) {
                StatCard("Participants", repository.participants.size.toString(), Modifier.weight(1f))
                StatCard("Registrations", repository.registrations.size.toString(), Modifier.weight(1f))
            }
        }
    }
}
