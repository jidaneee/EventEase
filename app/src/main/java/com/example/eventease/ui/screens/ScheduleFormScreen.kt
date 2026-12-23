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
import androidx.compose.ui.unit.dp
import com.example.eventease.data.AppRepository
import com.example.eventease.model.Event
import com.example.eventease.model.EventSchedule
import com.example.eventease.ui.components.DatePickerField
import com.example.eventease.ui.components.ErrorDialog
import com.example.eventease.ui.components.FormScaffold
import com.example.eventease.ui.components.FormTextField
import com.example.eventease.ui.components.TimePickerField

/** Module 4 — Add (Create) and Edit (Update) for one activity within an event. */
@Composable
fun ScheduleFormScreen(
    repository: AppRepository,
    event: Event,
    existingSchedule: EventSchedule?,
    onDone: () -> Unit
) {
    var activityName by remember { mutableStateOf(existingSchedule?.activityName ?: "") }
    var activityDate by remember { mutableStateOf(existingSchedule?.activityDate ?: event.date) }
    var startTime by remember { mutableStateOf(existingSchedule?.startTime ?: "") }
    var endTime by remember { mutableStateOf(existingSchedule?.endTime ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    FormScaffold(
        title = if (existingSchedule == null) "Add activity" else "Edit activity",
        onBack = onDone
    ) { modifier ->
        Column(modifier) {
            Text(
                "For: ${event.name}",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            FormTextField(value = activityName, onValueChange = { activityName = it }, label = "Activity name", modifier = Modifier.fillMaxWidth())
            DatePickerField(label = "Activity date", value = activityDate, onValueChange = { activityDate = it }, modifier = Modifier.fillMaxWidth())
            TimePickerField(label = "Start time", value = startTime, onValueChange = { startTime = it }, modifier = Modifier.fillMaxWidth())
            TimePickerField(label = "End time", value = endTime, onValueChange = { endTime = it }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    when {
                        activityName.isBlank() -> errorMessage = "Activity name is required."
                        activityDate.isBlank() || startTime.isBlank() || endTime.isBlank() ->
                            errorMessage = "Date, start time and end time are all required."
                        endTime <= startTime -> errorMessage = "End time must be later than start time."
                        else -> {
                            if (existingSchedule == null) {
                                repository.addSchedule(event.id, activityName.trim(), activityDate, startTime, endTime)
                            } else {
                                repository.updateSchedule(
                                    existingSchedule.copy(activityName = activityName.trim(), activityDate = activityDate, startTime = startTime, endTime = endTime)
                                )
                            }
                            onDone()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text("Save activity")
            }
        }
    }

    ErrorDialog(message = errorMessage, onDismiss = { errorMessage = null })
}
