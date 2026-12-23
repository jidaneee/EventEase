package com.example.eventease.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventease.data.AppRepository
import com.example.eventease.model.EVENT_STATUS_OPTIONS
import com.example.eventease.model.Event
import com.example.eventease.model.EventCategory
import com.example.eventease.model.Venue
import com.example.eventease.ui.components.DatePickerField
import com.example.eventease.ui.components.ErrorDialog
import com.example.eventease.ui.components.FormDropdownField
import com.example.eventease.ui.components.FormScaffold
import com.example.eventease.ui.components.FormTextField

/**
 * Module 1 — Add (Create) and Edit (Update).
 * existingEvent == null means Add; otherwise the form is pre-filled for Edit.
 * Venue, Category and Status are all dropdown-only so an invalid foreign key
 * or free-typed status can never be saved.
 */
@Composable
fun EventFormScreen(repository: AppRepository, existingEvent: Event?, onDone: () -> Unit) {
    var name by remember { mutableStateOf(existingEvent?.name ?: "") }
    var date by remember { mutableStateOf(existingEvent?.date ?: "") }
    var selectedVenue by remember {
        mutableStateOf(repository.venues.find { it.id == existingEvent?.venueId })
    }
    var selectedCategory by remember {
        mutableStateOf(repository.categories.find { it.id == existingEvent?.categoryId })
    }
    var status by remember { mutableStateOf(existingEvent?.status ?: EVENT_STATUS_OPTIONS.first()) }
    var description by remember { mutableStateOf(existingEvent?.description ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    FormScaffold(title = if (existingEvent == null) "Add event" else "Edit event", onBack = onDone) { modifier ->
        Column(modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            FormTextField(value = name, onValueChange = { name = it }, label = "Event name", modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Event date", value = date, onValueChange = { date = it }, modifier = Modifier.fillMaxWidth())
            FormDropdownField<Venue>(
                label = "Venue",
                options = repository.venues,
                selected = selectedVenue,
                optionLabel = { it.name },
                onSelected = { selectedVenue = it },
                modifier = Modifier.fillMaxWidth()
            )
            FormDropdownField<EventCategory>(
                label = "Category",
                options = repository.categories,
                selected = selectedCategory,
                optionLabel = { it.name },
                onSelected = { selectedCategory = it },
                modifier = Modifier.fillMaxWidth()
            )
            FormDropdownField<String>(
                label = "Status",
                options = EVENT_STATUS_OPTIONS,
                selected = status,
                optionLabel = { it },
                onSelected = { status = it },
                modifier = Modifier.fillMaxWidth()
            )
            FormTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description (optional)",
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val venue = selectedVenue
                    val category = selectedCategory
                    when {
                        name.isBlank() -> errorMessage = "Event name is required."
                        date.isBlank() -> errorMessage = "Event date is required."
                        venue == null -> errorMessage = "Please select a venue."
                        category == null -> errorMessage = "Please select a category."
                        else -> {
                            if (existingEvent == null) {
                                repository.addEvent(name.trim(), date, venue.id, category.id, status, description.trim())
                            } else {
                                repository.updateEvent(
                                    existingEvent.copy(
                                        name = name.trim(), date = date, status = status,
                                        description = description.trim(), venueId = venue.id, categoryId = category.id
                                    )
                                )
                            }
                            onDone()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text("Save event")
            }
        }
    }

    ErrorDialog(message = errorMessage, onDismiss = { errorMessage = null })
}
