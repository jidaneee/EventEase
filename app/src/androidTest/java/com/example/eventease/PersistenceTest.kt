package com.example.eventease

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.eventease.data.AppRepository
import com.example.eventease.data.EventEaseDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** CR-001 regression tests. Uses its own database file, never the real one. */
@RunWith(AndroidJUnit4::class)
class PersistenceTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val testDb = "persistence_test.db"
    private lateinit var database: EventEaseDatabase
    private lateinit var repository: AppRepository

    @Before
    fun setUp() {
        context.deleteDatabase(testDb)
        open()
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(testDb)
    }

    private fun open() {
        database = EventEaseDatabase(context, testDb)
        repository = AppRepository(database)
    }

    /** Same effect as closing and reopening the app. */
    private fun reopen() {
        database.close()
        open()
    }

    @Test
    fun newVenueSurvivesRestart() {
        repository.addVenue("Dewan Kuliah", "FKI", 120)
        reopen()
        assertTrue(repository.venues.any { it.name == "Dewan Kuliah" && it.capacity == 120 })
    }

    @Test
    fun sampleDataIsAddedOnlyOnce() {
        val before = repository.events.size
        reopen()
        assertEquals(before, repository.events.size)
    }

    @Test
    fun editedEventSurvivesRestart() {
        val event = repository.events.first()
        repository.updateEvent(event.copy(name = "Renamed"))
        reopen()
        assertEquals("Renamed", repository.events.first { it.id == event.id }.name)
        assertTrue(repository.scheduleForEvent(event.id).isNotEmpty())
    }

    @Test
    fun deletingEventAlsoDeletesItsScheduleAndRegistrations() {
        val event = repository.events.first()
        repository.deleteEvent(event)
        reopen()
        assertFalse(repository.events.any { it.id == event.id })
        assertFalse(repository.schedules.any { it.eventId == event.id })
        assertFalse(repository.registrations.any { it.eventId == event.id })
    }

    @Test
    fun venueInUseCannotBeDeleted() {
        val venue = repository.venues.first { v -> repository.events.any { it.venueId == v.id } }
        assertNotNull(repository.deleteVenue(venue))
        reopen()
        assertTrue(repository.venues.any { it.id == venue.id })
    }

    @Test
    fun duplicateRegistrationIsRejected() {
        val eventId = repository.events.first().id
        val error = repository.addRegistration("Aiman", "AIMAN.HAFIZ@mail.com", "", eventId, "2026-12-23")
        assertNotNull(error)
    }
}
