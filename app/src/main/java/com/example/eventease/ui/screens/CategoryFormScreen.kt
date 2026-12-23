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
import com.example.eventease.model.EventCategory
import com.example.eventease.ui.components.ErrorDialog
import com.example.eventease.ui.components.FormScaffold
import com.example.eventease.ui.components.FormTextField

/** Module 5 — Add (Create) and Edit (Update). */
@Composable
fun CategoryFormScreen(repository: AppRepository, existingCategory: EventCategory?, onDone: () -> Unit) {
    var name by remember { mutableStateOf(existingCategory?.name ?: "") }
    var description by remember { mutableStateOf(existingCategory?.description ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    FormScaffold(title = if (existingCategory == null) "Add category" else "Edit category", onBack = onDone) { modifier ->
        Column(modifier) {
            FormTextField(value = name, onValueChange = { name = it }, label = "Category name", modifier = Modifier.fillMaxWidth())
            FormTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description (optional)",
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Category name is required."
                    } else {
                        if (existingCategory == null) {
                            repository.addCategory(name.trim(), description.trim())
                        } else {
                            repository.updateCategory(existingCategory.copy(name = name.trim(), description = description.trim()))
                        }
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text("Save category")
            }
        }
    }

    ErrorDialog(message = errorMessage, onDismiss = { errorMessage = null })
}
