package com.example.gymbooking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequest(
    val firebaseUid: String,
    val email: String,
    val name: String?
)

@Serializable
data class CreateBookingRequest(
    val trainingId: Int
)
