package com.example.gymbooking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class BookingDto(
    val id: Int,
    val userId: Int,
    val trainingId: Int,
    val status: String,
    val bookedAt: String
)

fun BookingDto.toDomain() = com.example.gymbooking.domain.model.Booking(
    id = this.id,
    userId = this.userId,
    trainingId = this.trainingId,
    status = this.status,
    bookedAt = this.bookedAt
)
