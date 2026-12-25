package com.example.eventease.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.eventease.model.Event
import com.example.eventease.model.EventCategory
import com.example.eventease.model.EventSchedule
import com.example.eventease.model.Participant
import com.example.eventease.model.Registration
import com.example.eventease.model.Venue

/**
 * CR-001: on-device SQLite storage for EventEase.
 *
 * Uses SQLiteOpenHelper, which is part of the Android SDK, so no new Gradle
 * dependency or plugin is needed. Only AppRepository talks to this class.
 */
class EventEaseDatabase(
    context: Context,
    databaseName: String = "eventease.db"
) : SQLiteOpenHelper(context, databaseName, null, SCHEMA_VERSION) {

    /** True only when this launch created the database, so sample data is added once. */
    var isNewDatabase = false
        private set

    override fun onConfigure(db: SQLiteDatabase) {
        // SQLite ignores foreign keys unless they are switched on per connection.
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        createVersion1(db)
        migrate(db, fromVersion = 1)
        isNewDatabase = true
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        migrate(db, fromVersion = oldVersion)
    }

    /** Each future schema change adds one step here; released steps are never edited. */
    private fun migrate(db: SQLiteDatabase, fromVersion: Int) {
        // v1 -> v2 (CR-002): attendance flag. Existing rows become "not checked in".
        if (fromVersion < 2) {
            db.execSQL("ALTER TABLE registrations ADD COLUMN checked_in INTEGER NOT NULL DEFAULT 0")
        }
    }

    // ---- read ----
    fun loadVenues(): List<Venue> = readAll("venues") {
        Venue(id = int("id"), name = text("name"), location = text("location"), capacity = int("capacity"))
    }

    fun loadCategories(): List<EventCategory> = readAll("categories") {
        EventCategory(id = int("id"), name = text("name"), description = text("description"))
    }

    fun loadEvents(): List<Event> = readAll("events") {
        Event(
            id = int("id"), name = text("name"), date = text("date"), status = text("status"),
            description = text("description"), venueId = int("venue_id"), categoryId = int("category_id")
        )
    }

    fun loadSchedules(): List<EventSchedule> = readAll("schedules") {
        EventSchedule(
            id = int("id"), eventId = int("event_id"), activityName = text("activity_name"),
            activityDate = text("activity_date"), startTime = text("start_time"), endTime = text("end_time")
        )
    }

    fun loadParticipants(): List<Participant> = readAll("participants") {
        Participant(id = int("id"), name = text("name"), email = text("email"), phone = text("phone"))
    }

    fun loadRegistrations(): List<Registration> = readAll("registrations") {
        Registration(
            id = int("id"), eventId = int("event_id"), participantId = int("participant_id"),
            date = text("date"), status = text("status"), checkedIn = int("checked_in") == 1
        )
    }

    // ---- write (the id passed in is ignored on insert; SQLite generates it) ----
    fun insert(venue: Venue): Int = insertRow("venues", venue.toValues())
    fun insert(category: EventCategory): Int = insertRow("categories", category.toValues())
    fun insert(event: Event): Int = insertRow("events", event.toValues())
    fun insert(schedule: EventSchedule): Int = insertRow("schedules", schedule.toValues())
    fun insert(participant: Participant): Int = insertRow("participants", participant.toValues())
    fun insert(registration: Registration): Int = insertRow("registrations", registration.toValues())

    fun update(venue: Venue) = updateRow("venues", venue.id, venue.toValues())
    fun update(category: EventCategory) = updateRow("categories", category.id, category.toValues())
    fun update(event: Event) = updateRow("events", event.id, event.toValues())
    fun update(schedule: EventSchedule) = updateRow("schedules", schedule.id, schedule.toValues())
    fun update(registration: Registration) = updateRow("registrations", registration.id, registration.toValues())

    fun deleteVenue(id: Int) = deleteRow("venues", id)
    fun deleteCategory(id: Int) = deleteRow("categories", id)
    fun deleteEvent(id: Int) = deleteRow("events", id) // schedules and registrations cascade
    fun deleteSchedule(id: Int) = deleteRow("schedules", id)
    fun deleteRegistration(id: Int) = deleteRow("registrations", id)

    // ---- model -> row ----
    private fun Venue.toValues() = ContentValues().apply {
        put("name", name)
        put("location", location)
        put("capacity", capacity)
    }

    private fun EventCategory.toValues() = ContentValues().apply {
        put("name", name)
        put("description", description)
    }

    private fun Event.toValues() = ContentValues().apply {
        put("name", name)
        put("date", date)
        put("status", status)
        put("description", description)
        put("venue_id", venueId)
        put("category_id", categoryId)
    }

    private fun EventSchedule.toValues() = ContentValues().apply {
        put("event_id", eventId)
        put("activity_name", activityName)
        put("activity_date", activityDate)
        put("start_time", startTime)
        put("end_time", endTime)
    }

    private fun Participant.toValues() = ContentValues().apply {
        put("name", name)
        put("email", email)
        put("phone", phone)
    }

    private fun Registration.toValues() = ContentValues().apply {
        put("event_id", eventId)
        put("participant_id", participantId)
        put("date", date)
        put("status", status)
        put("checked_in", if (checkedIn) 1 else 0)
    }

    // ---- small helpers ----
    private fun insertRow(table: String, values: ContentValues): Int =
        writableDatabase.insertOrThrow(table, null, values).toInt()

    private fun updateRow(table: String, id: Int, values: ContentValues) {
        writableDatabase.update(table, values, "id = ?", arrayOf(id.toString()))
    }

    private fun deleteRow(table: String, id: Int) {
        writableDatabase.delete(table, "id = ?", arrayOf(id.toString()))
    }

    private fun <T> readAll(table: String, toModel: Cursor.() -> T): List<T> {
        val rows = mutableListOf<T>()
        readableDatabase.rawQuery("SELECT * FROM $table ORDER BY id", null).use { cursor ->
            while (cursor.moveToNext()) rows.add(cursor.toModel())
        }
        return rows
    }

    private fun Cursor.int(column: String): Int = getInt(getColumnIndexOrThrow(column))
    private fun Cursor.text(column: String): String = getString(getColumnIndexOrThrow(column))

    companion object {
        const val SCHEMA_VERSION = 2

        /** The first released schema. Never edit this; add a migration step instead. */
        fun createVersion1(db: SQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE venues (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, location TEXT NOT NULL, capacity INTEGER NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, description TEXT NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE events (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, date TEXT NOT NULL, status TEXT NOT NULL, description TEXT NOT NULL, " +
                    "venue_id INTEGER NOT NULL REFERENCES venues(id) ON DELETE RESTRICT, " +
                    "category_id INTEGER NOT NULL REFERENCES categories(id) ON DELETE RESTRICT)"
            )
            db.execSQL(
                "CREATE TABLE schedules (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "event_id INTEGER NOT NULL REFERENCES events(id) ON DELETE CASCADE, " +
                    "activity_name TEXT NOT NULL, activity_date TEXT NOT NULL, " +
                    "start_time TEXT NOT NULL, end_time TEXT NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE participants (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, email TEXT NOT NULL COLLATE NOCASE UNIQUE, phone TEXT NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE registrations (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "event_id INTEGER NOT NULL REFERENCES events(id) ON DELETE CASCADE, " +
                    "participant_id INTEGER NOT NULL REFERENCES participants(id) ON DELETE RESTRICT, " +
                    "date TEXT NOT NULL, status TEXT NOT NULL, UNIQUE (event_id, participant_id))"
            )
        }
    }
}
