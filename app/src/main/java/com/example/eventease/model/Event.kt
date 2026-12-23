package com.example.eventease.model

/** Module 1: Event Management — the core entity of the app. */
data class Event(
    val id: Int,
    val name: String,
    val date: String,        // yyyy-MM-dd
    val status: String = "Upcoming", // Upcoming, Ongoing, Completed, Cancelled
    val description: String = "",
    val venueId: Int,
    val categoryId: Int
)

val EVENT_STATUS_OPTIONS = listOf("Upcoming", "Ongoing", "Completed", "Cancelled")
