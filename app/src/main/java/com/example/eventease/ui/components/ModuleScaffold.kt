package com.example.eventease.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/** One entry per bottom-navigation destination, in wireframe order. */
enum class AppDestination(val label: String) {
    DASHBOARD("Home"),
    EVENTS("Events"),
    VENUES("Venues"),
    PARTICIPANTS("Guests"),
    SCHEDULE("Schedule"),
    CATEGORIES("Tags")
}

private fun iconFor(destination: AppDestination): ImageVector = when (destination) {
    AppDestination.DASHBOARD -> Icons.Filled.Home
    AppDestination.EVENTS -> Icons.Filled.CalendarMonth
    AppDestination.VENUES -> Icons.Filled.LocationOn
    AppDestination.PARTICIPANTS -> Icons.Filled.Groups
    AppDestination.SCHEDULE -> Icons.Filled.Schedule
    AppDestination.CATEGORIES -> Icons.Filled.Category
}

/**
 * Shared shell for every top-level screen: a top app bar (title + logout)
 * and a bottom navigation bar across the six destinations (Figure 3 series
 * in the design report). This replaces the navigation drawer from the
 * original design with something that needs zero extra dependencies.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModuleScaffold(
    title: String,
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    onLogout: () -> Unit,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Log out")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == currentDestination,
                        onClick = { onNavigate(destination) },
                        icon = { Icon(iconFor(destination), contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        },
        floatingActionButton = floatingActionButton
    ) { innerPadding ->
        content(Modifier.padding(innerPadding).fillMaxSize())
    }
}
