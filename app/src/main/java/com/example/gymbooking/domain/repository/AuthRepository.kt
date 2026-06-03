package com.example.gymbooking.domain.repository

import com.example.gymbooking.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>

    suspend fun deleteFirebaseUser(): Result<Unit>
    suspend fun register(email: String, password: String, name: String?): Result<User>
    suspend fun getFirebaseToken(): String?
    fun getCurrentUser(): User?
    fun logout()
}