package com.example.gymbooking.domain.usecase

import com.example.gymbooking.domain.model.Booking
import com.example.gymbooking.domain.repository.GymRepository

class BookTrainingUseCase(private val gymRepository: GymRepository) {
    suspend operator fun invoke(trainingId: Int): Result<Booking> {
        return gymRepository.bookTraining(trainingId)
    }
}
