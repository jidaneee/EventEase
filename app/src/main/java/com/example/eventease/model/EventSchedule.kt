package com.example.eventease.model

/** Module 4: Event Schedule Management — one activity within an event. */
data class EventSchedule(
    val id: Int,
    val eventId: Int,
    val activityName: String,
    val activityDate: String, // yyyy-MM-dd — allows activities on different days
    val startTime: String,    // HH:mm
    val endTime: String
)
