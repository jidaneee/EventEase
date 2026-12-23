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
import com.example.eventease.model.Event
import com.example.eventease.ui.components.DatePickerField
import com.example.eventease.ui.components.ErrorDialog
import com.example.eventease.ui.components.FormDropdownField
import com.example.eventease.ui.components.FormScaffold
import com.example.eventease.ui.components.FormTextField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Module 3 — Add (Create): registers a participant (new or existing,
 * matched by email) to a chosen event. The repository rejects a duplicate
 * registration for the same event, which is surfaced here as an error.
 */
@Composable
fun ParticipantFormScreen(repository: AppRepository, onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedEvent by remember { mutableStateOf<Event?>(repository.events.firstOrNull()) }
    var registrationDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val emailPattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    FormScaffold(title = "Register participant", onBack = onDone) { modifier ->
        Column(modifier) {
            FormTextField(value = name, onValueChange = { name = it }, label = "Participant name", modifier = Modifier.fillMaxWidth())
            FormTextField(
                value = email, onValueChange = { email = it }, label = "Email",
                keyboardType = KeyboardType.Email, modifier = Modifier.fillMaxWidth()
            )
            FormTextField(
                value = phone, onValueChange = { phone = it }, label = "Phone number (optional)",
                keyboardType = KeyboardType.Phone, modifier = Modifier.fillMaxWidth()
            )
            FormDropdownField<Event>(
                label = "Event",
                options = repository.events,
                selected = selectedEvent,
                optionLabel = { it.name },
                onSelected = { selectedEvent = it },
                modifier = Modifier.fillMaxWidth()
            )
            DatePickerField(
                label = "Registration date", value = registrationDate,
                onValueChange = { registrationDate = it }, modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val event = selectedEvent
                    when {
                        name.isBlank() -> errorMessage = "Participant name is required."
                        !emailPattern.matches(email.trim()) -> errorMessage = "Please enter a valid email address."
                        event == null -> errorMessage = "Please select an event."
                        else -> {
                            val error = repository.addRegistration(name.trim(), email.trim(), phone.trim(), event.id, registrationDate)
                            if (error != null) errorMessage = error else onDone()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text("Save registration")
            }
        }
    }

    ErrorDialog(message = errorMessage, onDismiss = { errorMessage = null })
}
