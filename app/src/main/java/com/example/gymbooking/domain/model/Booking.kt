package com.example.gymbooking.domain.model

data class Booking(
    val id: Int,
    val userId: Int,
    val trainingId: Int,
    val status: String,
    val bookedAt: String
)