package com.example.eventease.model

/**
 * Module 3: Participant Registration — links a Participant to an Event.
 * A participant may only be registered once per event (enforced in
 * AppRepository.addRegistration).
 */
data class Registration(
    val id: Int,
    val eventId: Int,
    val participantId: Int,
    val date: String,
    val status: String = "Confirmed", // Confirmed, Pending, Cancelled
    val checkedIn: Boolean = false // CR-002: attended the event
)

val REGISTRATION_STATUS_OPTIONS = listOf("Confirmed", "Pending", "Cancelled")
