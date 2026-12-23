package com.example.eventease

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.eventease.data.AppRepository
import com.example.eventease.data.EventEaseDatabase
import com.example.eventease.model.Event
import com.example.eventease.model.EventCategory
import com.example.eventease.model.EventSchedule
import com.example.eventease.model.Venue
import com.example.eventease.ui.components.AppDestination
import com.example.eventease.ui.screens.CategoryFormScreen
import com.example.eventease.ui.screens.CategoryListScreen
import com.example.eventease.ui.screens.DashboardScreen
import com.example.eventease.ui.screens.EventFormScreen
import com.example.eventease.ui.screens.EventListScreen
import com.example.eventease.ui.screens.LoginScreen
import com.example.eventease.ui.screens.ParticipantFormScreen
import com.example.eventease.ui.screens.ParticipantListScreen
import com.example.eventease.ui.screens.ScheduleFormScreen
import com.example.eventease.ui.screens.ScheduleListScreen
import com.example.eventease.ui.screens.VenueFormScreen
import com.example.eventease.ui.screens.VenueListScreen
import com.example.eventease.ui.theme.EventEaseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EventEaseTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EventEaseApp()
                }
            }
        }
    }
}

/** Every screen the app can show. There is no Navigation library here on
 *  purpose — with only a dozen flat screens, a plain "which screen is this"
 *  state switch is simpler and has no extra dependency to configure. */
private sealed class Screen {
    data object Login : Screen()
    data object Dashboard : Screen()
    data object EventList : Screen()
    data class EventForm(val event: Event?) : Screen()
    data object VenueList : Screen()
    data class VenueForm(val venue: Venue?) : Screen()
    data object ParticipantList : Screen()
    data object ParticipantForm : Screen()
    data object ScheduleList : Screen()
    data class ScheduleForm(val event: Event, val schedule: EventSchedule?) : Screen()
    data object CategoryList : Screen()
    data class CategoryForm(val category: EventCategory?) : Screen()
}

private fun AppDestination.toScreen(): Screen = when (this) {
    AppDestination.DASHBOARD -> Screen.Dashboard
    AppDestination.EVENTS -> Screen.EventList
    AppDestination.VENUES -> Screen.VenueList
    AppDestination.PARTICIPANTS -> Screen.ParticipantList
    AppDestination.SCHEDULE -> Screen.ScheduleList
    AppDestination.CATEGORIES -> Screen.CategoryList
}

@Composable
fun EventEaseApp() {
    // One repository instance for the app session, backed by SQLite (CR-001).
    val context = LocalContext.current.applicationContext
    val repository = remember { AppRepository(EventEaseDatabase(context)) }
    var screen by remember { mutableStateOf<Screen>(Screen.Login) }

    when (val current = screen) {
        is Screen.Login -> LoginScreen(
            repository = repository,
            onLoginSuccess = { screen = Screen.Dashboard }
        )

        is Screen.Dashboard -> DashboardScreen(
            repository = repository,
            onNavigate = { screen = it.toScreen() },
            onLogout = { screen = Screen.Login }
        )

        is Screen.EventList -> EventListScreen(
            repository = repository,
            onNavigate = { screen = it.toScreen() },
            onLogout = { screen = Screen.Login },
            onAddEvent = { screen = Screen.EventForm(null) },
            onEditEvent = { screen = Screen.EventForm(it) }
        )
        is Screen.EventForm -> EventFormScreen(
            repository = repository,
            existingEvent = current.event,
            onDone = { screen = Screen.EventList }
        )

        is Screen.VenueList -> VenueListScreen(
            repository = repository,
            onNavigate = { screen = it.toScreen() },
            onLogout = { screen = Screen.Login },
            onAddVenue = { screen = Screen.VenueForm(null) },
            onEditVenue = { screen = Screen.VenueForm(it) }
        )
        is Screen.VenueForm -> VenueFormScreen(
            repository = repository,
            existingVenue = current.venue,
            onDone = { screen = Screen.VenueList }
        )

        is Screen.ParticipantList -> ParticipantListScreen(
            repository = repository,
            onNavigate = { screen = it.toScreen() },
            onLogout = { screen = Screen.Login },
            onAddRegistration = { screen = Screen.ParticipantForm }
        )
        is Screen.ParticipantForm -> ParticipantFormScreen(
            repository = repository,
            onDone = { screen = Screen.ParticipantList }
        )

        is Screen.ScheduleList -> ScheduleListScreen(
            repository = repository,
            onNavigate = { screen = it.toScreen() },
            onLogout = { screen = Screen.Login },
            onAddActivity = { event -> screen = Screen.ScheduleForm(event, null) },
            onEditActivity = { event, activity -> screen = Screen.ScheduleForm(event, activity) }
        )
        is Screen.ScheduleForm -> ScheduleFormScreen(
            repository = repository,
            event = current.event,
            existingSchedule = current.schedule,
            onDone = { screen = Screen.ScheduleList }
        )

        is Screen.CategoryList -> CategoryListScreen(
            repository = repository,
            onNavigate = { screen = it.toScreen() },
            onLogout = { screen = Screen.Login },
            onAddCategory = { screen = Screen.CategoryForm(null) },
            onEditCategory = { screen = Screen.CategoryForm(it) }
        )
        is Screen.CategoryForm -> CategoryFormScreen(
            repository = repository,
            existingCategory = current.category,
            onDone = { screen = Screen.CategoryList }
        )
    }
}
