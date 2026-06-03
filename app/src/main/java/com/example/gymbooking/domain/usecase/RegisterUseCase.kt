package com.example.gymbooking.domain.usecase

import com.example.gymbooking.domain.model.User
import com.example.gymbooking.domain.repository.AuthRepository

class RegisterUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, name: String): Result<User> {
        return authRepository.register(email, password, name)
    }
}
