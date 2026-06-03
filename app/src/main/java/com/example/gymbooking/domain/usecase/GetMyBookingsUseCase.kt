package com.example.gymbooking.domain.usecase

import com.example.gymbooking.domain.model.Booking
import com.example.gymbooking.domain.repository.GymRepository

class GetMyBookingsUseCase(private val gymRepository: GymRepository) {
    suspend operator fun invoke(): Result<List<Booking>> {
        return gymRepository.getMyBookings()
    }
}
