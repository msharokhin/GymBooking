package com.example.gymbooking.domain.usecase

import com.example.gymbooking.domain.repository.GymRepository

class CancelBookingUseCase(private val gymRepository: GymRepository) {
    suspend operator fun invoke(bookingId: Int): Result<Unit> {
        return gymRepository.cancelBooking(bookingId)
    }
}