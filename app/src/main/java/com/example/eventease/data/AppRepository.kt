package com.example.eventease.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.eventease.model.Event
import com.example.eventease.model.EventCategory
import com.example.eventease.model.EventSchedule
import com.example.eventease.model.Participant
import com.example.eventease.model.Registration
import com.example.eventease.model.Venue

/**
 * Single data layer for the whole app. The lists below are what the screens
 * observe; every change is also written to SQLite through EventEaseDatabase
 * (CR-001), so data survives screen rotation and closing the app. Validation and
 * referential-integrity rules are checked here first, so the user gets a clear
 * message, and are enforced again by the database constraints.
 */
class AppRepository(private val database: EventEaseDatabase) {

    // ---- backing lists (Compose-observable, so the UI recomposes on change) ----
    val venues: SnapshotStateList<Venue> = mutableStateListOf()
    val categories: SnapshotStateList<EventCategory> = mutableStateListOf()
    val events: SnapshotStateList<Event> = mutableStateListOf()
    val schedules: SnapshotStateList<EventSchedule> = mutableStateListOf()
    val participants: SnapshotStateList<Participant> = mutableStateListOf()
    val registrations: SnapshotStateList<Registration> = mutableStateListOf()

    init {
        venues.addAll(database.loadVenues())
        categories.addAll(database.loadCategories())
        events.addAll(database.loadEvents())
        schedules.addAll(database.loadSchedules())
        participants.addAll(database.loadParticipants())
        registrations.addAll(database.loadRegistrations())
        if (database.isNewDatabase) seedSampleData()
    }

    // =====================================================================
    // Module 6: Login/Logout (hardcoded single account — mandatory module,
    // intentionally minimal since it is not counted toward the four modules)
    // =====================================================================
    fun login(username: String, password: String): Boolean =
        username.trim() == "organizer" && password == "password123"

    // =====================================================================
    // Module 2: Venue Management
    // =====================================================================
    fun addVenue(name: String, location: String, capacity: Int) {
        val venue = Venue(id = 0, name = name, location = location, capacity = capacity)
        venues.add(venue.copy(id = database.insert(venue)))
    }

    fun updateVenue(venue: Venue) {
        val index = venues.indexOfFirst { it.id == venue.id }
        if (index != -1) {
            database.update(venue)
            venues[index] = venue
        }
    }

    /** Returns an error message if the delete is blocked, or null on success (RESTRICT rule). */
    fun deleteVenue(venue: Venue): String? {
        val inUse = events.any { it.venueId == venue.id }
        if (inUse) return "Cannot delete \"${venue.name}\" — it is still hosting one or more events."
        database.deleteVenue(venue.id)
        venues.removeAll { it.id == venue.id }
        return null
    }

    // =====================================================================
    // Module 5: Event Category Management
    // =====================================================================
    fun addCategory(name: String, description: String) {
        val category = EventCategory(id = 0, name = name, description = description)
        categories.add(category.copy(id = database.insert(category)))
    }

    fun updateCategory(category: EventCategory) {
        val index = categories.indexOfFirst { it.id == category.id }
        if (index != -1) {
            database.update(category)
            categories[index] = category
        }
    }

    fun deleteCategory(category: EventCategory): String? {
        val inUse = events.any { it.categoryId == category.id }
        if (inUse) return "Cannot delete \"${category.name}\" — it is still used by one or more events."
        database.deleteCategory(category.id)
        categories.removeAll { it.id == category.id }
        return null
    }

    // =====================================================================
    // Module 1: Event Management
    // =====================================================================
    fun addEvent(name: String, date: String, venueId: Int, categoryId: Int, status: String, description: String) {
        val event = Event(
            id = 0, name = name, date = date, status = status,
            description = description, venueId = venueId, categoryId = categoryId
        )
        events.add(event.copy(id = database.insert(event)))
    }

    fun updateEvent(event: Event) {
        val index = events.indexOfFirst { it.id == event.id }
        if (index != -1) {
            database.update(event)
            events[index] = event
        }
    }

    /** CASCADE rule: removing an event also removes its schedule and registrations. */
    fun deleteEvent(event: Event) {
        database.deleteEvent(event.id)
        events.removeAll { it.id == event.id }
        schedules.removeAll { it.eventId == event.id }
        registrations.removeAll { it.eventId == event.id }
    }

    fun venueName(venueId: Int): String = venues.find { it.id == venueId }?.name ?: "Unknown venue"
    fun categoryName(categoryId: Int): String = categories.find { it.id == categoryId }?.name ?: "Unknown category"

    // =====================================================================
    // Module 4: Event Schedule Management
    // =====================================================================
    fun addSchedule(eventId: Int, activityName: String, activityDate: String, startTime: String, endTime: String) {
        val schedule = EventSchedule(
            id = 0, eventId = eventId, activityName = activityName,
            activityDate = activityDate, startTime = startTime, endTime = endTime
        )
        schedules.add(schedule.copy(id = database.insert(schedule)))
    }

    fun updateSchedule(schedule: EventSchedule) {
        val index = schedules.indexOfFirst { it.id == schedule.id }
        if (index != -1) {
            database.update(schedule)
            schedules[index] = schedule
        }
    }

    fun deleteSchedule(schedule: EventSchedule) {
        database.deleteSchedule(schedule.id)
        schedules.removeAll { it.id == schedule.id }
    }

    fun scheduleForEvent(eventId: Int): List<EventSchedule> =
        schedules.filter { it.eventId == eventId }.sortedWith(compareBy({ it.activityDate }, { it.startTime }))

    // =====================================================================
    // Module 3: Participant Registration
    // =====================================================================

    /**
     * Reuses an existing participant by email, or creates a new one, then
     * registers them to the event. Returns an error message on failure
     * (duplicate registration, or venue full: CR-003), or null on success.
     */
    fun addRegistration(name: String, email: String, phone: String, eventId: Int, date: String): String? {
        val existing = participants.find { it.email.equals(email, ignoreCase = true) }

        // Both checks run before anything is saved, so a rejected registration
        // never leaves an unused participant record behind.
        val alreadyRegistered = registrations.any { it.eventId == eventId && it.participantId == existing?.id }
        if (alreadyRegistered) return "This participant is already registered for this event."
        if (isEventFull(eventId)) return "This event is full. The venue capacity has been reached."

        val participantId = existing?.id ?: run {
            val newParticipant = Participant(id = 0, name = name, email = email, phone = phone)
            val newId = database.insert(newParticipant)
            participants.add(newParticipant.copy(id = newId))
            newId
        }

        val registration = Registration(id = 0, eventId = eventId, participantId = participantId, date = date)
        registrations.add(registration.copy(id = database.insert(registration)))
        return null
    }

    fun updateRegistrationStatus(registration: Registration, newStatus: String) {
        val index = registrations.indexOfFirst { it.id == registration.id }
        if (index != -1) {
            val updated = registrations[index].copy(status = newStatus)
            database.update(updated)
            registrations[index] = updated
        }
    }

    fun deleteRegistration(registration: Registration) {
        database.deleteRegistration(registration.id)
        registrations.removeAll { it.id == registration.id }
    }

    /** CR-003: cancelled registrations do not take up a place. */
    fun isEventFull(eventId: Int): Boolean {
        val event = events.find { it.id == eventId } ?: return false
        val capacity = venues.find { it.id == event.venueId }?.capacity ?: return false
        val taken = registrations.count { it.eventId == eventId && it.status != "Cancelled" }
        return taken >= capacity
    }

    fun participantName(participantId: Int): String = participants.find { it.id == participantId }?.name ?: "Unknown"
    fun participantEmail(participantId: Int): String = participants.find { it.id == participantId }?.email ?: ""
    fun eventName(eventId: Int): String = events.find { it.id == eventId }?.name ?: "Unknown event"

    // =====================================================================
    // Seed data — added once, when the database is first created
    // =====================================================================
    private fun seedSampleData() {
        addCategory("Seminar", "Talks and knowledge-sharing sessions")
        addCategory("Workshop", "Hands-on, skill-building sessions")
        addCategory("Competition", "Contests and challenges")

        addVenue("Hall A", "Main building, level 1", 300)
        addVenue("Lab 3", "Engineering block", 40)
        addVenue("Auditorium", "East wing", 500)

        addEvent("Tech Symposium 2026", "2026-07-24", venueId = 1, categoryId = 1, status = "Upcoming", description = "Annual technology symposium.")
        addEvent("Robotics Workshop", "2026-08-10", venueId = 2, categoryId = 2, status = "Upcoming", description = "Hands-on robotics building session.")

        addSchedule(eventId = 1, activityName = "Registration & check-in", activityDate = "2026-07-24", startTime = "08:00", endTime = "09:00")
        addSchedule(eventId = 1, activityName = "Opening keynote", activityDate = "2026-07-24", startTime = "09:00", endTime = "10:00")
        addSchedule(eventId = 1, activityName = "Closing panel", activityDate = "2026-07-25", startTime = "10:00", endTime = "11:00")

        addRegistration(name = "Aiman Hafiz", email = "aiman.hafiz@mail.com", phone = "012-3456789", eventId = 1, date = "2026-06-01")
    }
}
