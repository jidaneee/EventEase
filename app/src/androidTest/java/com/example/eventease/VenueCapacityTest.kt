package com.example.eventease

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.eventease.data.AppRepository
import com.example.eventease.data.EventEaseDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** CR-003 regression tests: an event cannot take more people than its venue holds. */
@RunWith(AndroidJUnit4::class)
class VenueCapacityTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val testDb = "capacity_test.db"
    private lateinit var database: EventEaseDatabase
    private lateinit var repository: AppRepository
    private var eventId = 0

    @Before
    fun setUp() {
        context.deleteDatabase(testDb)
        database = EventEaseDatabase(context, testDb)
        repository = AppRepository(database)
        repository.addVenue("Small room", "FKI", 2)
        repository.addEvent(
            "Small event", "2026-12-30", repository.venues.last().id,
            repository.categories.first().id, "Upcoming", ""
        )
        eventId = repository.events.last().id
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(testDb)
    }

    private fun register(email: String) = repository.addRegistration("Guest", email, "", eventId, "2026-12-23")

    @Test
    fun registrationIsRejectedWhenVenueIsFull() {
        assertNull(register("a@mail.com"))
        assertNull(register("b@mail.com"))
        val participantsBefore = repository.participants.size
        assertNotNull(register("c@mail.com"))
        assertEquals(participantsBefore, repository.participants.size)
    }

    @Test
    fun cancelledRegistrationFreesAPlace() {
        register("a@mail.com")
        register("b@mail.com")
        val first = repository.registrations.first { it.eventId == eventId }
        repository.updateRegistrationStatus(first, "Cancelled")
        assertNull(register("c@mail.com"))
    }
}
