package com.example.eventease

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.eventease.data.AppRepository
import com.example.eventease.data.EventEaseDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** CR-002 regression tests: check-in works, and upgrading schema v1 to v2 keeps old data. */
@RunWith(AndroidJUnit4::class)
class CheckInMigrationTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val testDb = "migration_test.db"
    private var database: EventEaseDatabase? = null

    @Before
    fun setUp() {
        context.deleteDatabase(testDb)
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(testDb)
    }

    private fun open(): AppRepository {
        database?.close()
        val newDatabase = EventEaseDatabase(context, testDb)
        database = newDatabase
        return AppRepository(newDatabase)
    }

    @Test
    fun checkInSurvivesRestart() {
        val repository = open()
        repository.setCheckedIn(repository.registrations.first(), true)
        assertTrue(open().registrations.first().checkedIn)
    }

    @Test
    fun upgradeFromVersion1KeepsExistingRegistrations() {
        // Build a database exactly as the CR-001 version of the app left it.
        val path = context.getDatabasePath(testDb)
        path.parentFile?.mkdirs()
        val old = SQLiteDatabase.openOrCreateDatabase(path, null)
        EventEaseDatabase.createVersion1(old)
        old.execSQL("INSERT INTO venues (name, location, capacity) VALUES ('Hall', 'FKI', 50)")
        old.execSQL("INSERT INTO categories (name, description) VALUES ('Talk', '')")
        old.execSQL(
            "INSERT INTO events (name, date, status, description, venue_id, category_id) " +
                "VALUES ('Old event', '2026-12-01', 'Upcoming', '', 1, 1)"
        )
        old.execSQL("INSERT INTO participants (name, email, phone) VALUES ('Old guest', 'old@mail.com', '')")
        old.execSQL(
            "INSERT INTO registrations (event_id, participant_id, date, status) " +
                "VALUES (1, 1, '2026-12-01', 'Confirmed')"
        )
        old.version = 1
        old.close()

        val repository = open()

        assertEquals("Old event", repository.events.single().name)
        assertEquals(1, repository.registrations.size)
        assertFalse(repository.registrations.single().checkedIn)
    }
}
