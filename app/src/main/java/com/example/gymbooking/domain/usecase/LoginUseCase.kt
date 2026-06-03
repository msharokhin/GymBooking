package com.example.gymbooking.domain.usecase

import com.example.gymbooking.domain.model.User
import com.example.gymbooking.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        return authRepository.login(email, password)
    }
}
