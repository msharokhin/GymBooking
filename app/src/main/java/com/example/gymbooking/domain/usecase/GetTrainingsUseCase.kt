package com.example.gymbooking.domain.usecase

import com.example.gymbooking.domain.model.Training
import com.example.gymbooking.domain.repository.GymRepository

class GetTrainingsUseCase(private val gymRepository: GymRepository) {
    suspend operator fun invoke(): Result<List<Training>> {
        return gymRepository.getTrainings()
    }
}
