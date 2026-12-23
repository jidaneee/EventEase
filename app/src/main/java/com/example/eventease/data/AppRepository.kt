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
 * Single in-memory data layer for the whole app. There is no Room/SQLite
 * here on purpose — this keeps the project buildable with zero extra Gradle
 * plugins. Everything still goes through one place (this class), so the
 * same validation and referential-integrity rules from the design report
 * still apply; they are just enforced in plain Kotlin instead of by a
 * database engine. Data resets when the app process is killed, which is
 * fine for demoing the required CRUD flows.
 */
class AppRepository {

    // ---- backing lists (Compose-observable, so the UI recomposes on change) ----
    val venues: SnapshotStateList<Venue> = mutableStateListOf()
    val categories: SnapshotStateList<EventCategory> = mutableStateListOf()
    val events: SnapshotStateList<Event> = mutableStateListOf()
    val schedules: SnapshotStateList<EventSchedule> = mutableStateListOf()
    val participants: SnapshotStateList<Participant> = mutableStateListOf()
    val registrations: SnapshotStateList<Registration> = mutableStateListOf()

    // ---- simple auto-increment counters, standing in for Room's autoGenerate ----
    private var nextVenueId = 1
    private var nextCategoryId = 1
    private var nextEventId = 1
    private var nextScheduleId = 1
    private var nextParticipantId = 1
    private var nextRegistrationId = 1

    init {
        seedSampleData()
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
        venues.add(Venue(id = nextVenueId++, name = name, location = location, capacity = capacity))
    }

    fun updateVenue(venue: Venue) {
        val index = venues.indexOfFirst { it.id == venue.id }
        if (index != -1) venues[index] = venue
    }

    /** Returns an error message if the delete is blocked, or null on success (RESTRICT rule). */
    fun deleteVenue(venue: Venue): String? {
        val inUse = events.any { it.venueId == venue.id }
        if (inUse) return "Cannot delete \"${venue.name}\" — it is still hosting one or more events."
        venues.remove(venue)
        return null
    }

    // =====================================================================
    // Module 5: Event Category Management
    // =====================================================================
    fun addCategory(name: String, description: String) {
        categories.add(EventCategory(id = nextCategoryId++, name = name, description = description))
    }

    fun updateCategory(category: EventCategory) {
        val index = categories.indexOfFirst { it.id == category.id }
        if (index != -1) categories[index] = category
    }

    fun deleteCategory(category: EventCategory): String? {
        val inUse = events.any { it.categoryId == category.id }
        if (inUse) return "Cannot delete \"${category.name}\" — it is still used by one or more events."
        categories.remove(category)
        return null
    }

    // =====================================================================
    // Module 1: Event Management
    // =====================================================================
    fun addEvent(name: String, date: String, venueId: Int, categoryId: Int, status: String, description: String) {
        events.add(
            Event(
                id = nextEventId++, name = name, date = date, status = status,
                description = description, venueId = venueId, categoryId = categoryId
            )
        )
    }

    fun updateEvent(event: Event) {
        val index = events.indexOfFirst { it.id == event.id }
        if (index != -1) events[index] = event
    }

    /** CASCADE rule: removing an event also removes its schedule and registrations. */
    fun deleteEvent(event: Event) {
        events.remove(event)
        schedules.removeAll { it.eventId == event.id }
        registrations.removeAll { it.eventId == event.id }
    }

    fun venueName(venueId: Int): String = venues.find { it.id == venueId }?.name ?: "Unknown venue"
    fun categoryName(categoryId: Int): String = categories.find { it.id == categoryId }?.name ?: "Unknown category"

    // =====================================================================
    // Module 4: Event Schedule Management
    // =====================================================================
    fun addSchedule(eventId: Int, activityName: String, activityDate: String, startTime: String, endTime: String) {
        schedules.add(
            EventSchedule(
                id = nextScheduleId++, eventId = eventId, activityName = activityName,
                activityDate = activityDate, startTime = startTime, endTime = endTime
            )
        )
    }

    fun updateSchedule(schedule: EventSchedule) {
        val index = schedules.indexOfFirst { it.id == schedule.id }
        if (index != -1) schedules[index] = schedule
    }

    fun deleteSchedule(schedule: EventSchedule) {
        schedules.remove(schedule)
    }

    fun scheduleForEvent(eventId: Int): List<EventSchedule> =
        schedules.filter { it.eventId == eventId }.sortedWith(compareBy({ it.activityDate }, { it.startTime }))

    // =====================================================================
    // Module 3: Participant Registration
    // =====================================================================

    /**
     * Reuses an existing participant by email, or creates a new one, then
     * registers them to the event. Returns an error message on failure
     * (e.g. duplicate registration), or null on success.
     */
    fun addRegistration(name: String, email: String, phone: String, eventId: Int, date: String): String? {
        val existing = participants.find { it.email.equals(email, ignoreCase = true) }
        val participantId = existing?.id ?: run {
            val newParticipant = Participant(id = nextParticipantId++, name = name, email = email, phone = phone)
            participants.add(newParticipant)
            newParticipant.id
        }

        val alreadyRegistered = registrations.any { it.eventId == eventId && it.participantId == participantId }
        if (alreadyRegistered) return "This participant is already registered for this event."

        registrations.add(Registration(id = nextRegistrationId++, eventId = eventId, participantId = participantId, date = date))
        return null
    }

    fun updateRegistrationStatus(registration: Registration, newStatus: String) {
        val index = registrations.indexOfFirst { it.id == registration.id }
        if (index != -1) registrations[index] = registration.copy(status = newStatus)
    }

    fun deleteRegistration(registration: Registration) {
        registrations.remove(registration)
    }

    fun participantName(participantId: Int): String = participants.find { it.id == participantId }?.name ?: "Unknown"
    fun participantEmail(participantId: Int): String = participants.find { it.id == participantId }?.email ?: ""
    fun eventName(eventId: Int): String = events.find { it.id == eventId }?.name ?: "Unknown event"

    // =====================================================================
    // Seed data — gives every list something to show on first launch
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
