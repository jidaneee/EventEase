package com.example.eventease.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.eventease.data.AppRepository
import com.example.eventease.model.Venue
import com.example.eventease.ui.components.ErrorDialog
import com.example.eventease.ui.components.FormScaffold
import com.example.eventease.ui.components.FormTextField

/** Module 2 — Add (Create) and Edit (Update). Same pattern as the Event form. */
@Composable
fun VenueFormScreen(repository: AppRepository, existingVenue: Venue?, onDone: () -> Unit) {
    var name by remember { mutableStateOf(existingVenue?.name ?: "") }
    var location by remember { mutableStateOf(existingVenue?.location ?: "") }
    var capacityText by remember { mutableStateOf(existingVenue?.capacity?.toString() ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    FormScaffold(title = if (existingVenue == null) "Add venue" else "Edit venue", onBack = onDone) { modifier ->
        Column(modifier) {
            FormTextField(value = name, onValueChange = { name = it }, label = "Venue name", modifier = Modifier.fillMaxWidth())
            FormTextField(value = location, onValueChange = { location = it }, label = "Location", modifier = Modifier.fillMaxWidth())
            FormTextField(
                value = capacityText,
                onValueChange = { capacityText = it },
                label = "Capacity",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val capacity = capacityText.toIntOrNull()
                    when {
                        name.isBlank() -> errorMessage = "Venue name is required."
                        location.isBlank() -> errorMessage = "Location is required."
                        capacity == null || capacity <= 0 -> errorMessage = "Capacity must be a positive whole number."
                        else -> {
                            if (existingVenue == null) {
                                repository.addVenue(name.trim(), location.trim(), capacity)
                            } else {
                                repository.updateVenue(existingVenue.copy(name = name.trim(), location = location.trim(), capacity = capacity))
                            }
                            onDone()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text("Save venue")
            }
        }
    }

    ErrorDialog(message = errorMessage, onDismiss = { errorMessage = null })
}
