package com.example.eventease.model

/** Master participant record, reused across registrations by matching email. */
data class Participant(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String = ""
)
