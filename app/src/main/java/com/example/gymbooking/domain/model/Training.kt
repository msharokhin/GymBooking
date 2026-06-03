package com.example.gymbooking.domain.model

data class Training(
    val id: Int,
    val gymName: String,
    val trainerName: String,
    val dateTime: String,
    val capacity: Int,
    val availableSlots: Int
)