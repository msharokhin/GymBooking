package com.example.gymbooking.domain.usecase

import com.example.gymbooking.domain.repository.GymRepository

class DeleteTrainingUseCase(private val gymRepository: GymRepository) {
    suspend operator fun invoke(trainingId: Int): Result<Unit> {
        return gymRepository.deleteTraining(trainingId)
    }
}