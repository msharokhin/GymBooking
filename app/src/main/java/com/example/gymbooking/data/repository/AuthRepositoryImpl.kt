package com.example.gymbooking.data.repository

import com.example.gymbooking.data.remote.GymApiService
import com.example.gymbooking.data.remote.dto.CreateUserRequest
import com.example.gymbooking.data.remote.dto.toDomain
import com.example.gymbooking.domain.model.User
import com.example.gymbooking.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(private val apiService: GymApiService) : AuthRepository {

    private val firebaseAuth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Пользователь не найден"))

            val tokenResult = firebaseUser.getIdToken(true).await()
            val token = tokenResult.token ?: return Result.failure(Exception("Не удалось получить JWT токен"))

            val userDto = apiService.syncUser(
                token = token,
                request = CreateUserRequest(
                    firebaseUid = firebaseUser.uid,
                    email = firebaseUser.email ?: email,
                    name = firebaseUser.displayName
                )
            )
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(email: String, password: String, name: String?): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Ошибка создания аккаунта"))

            val tokenResult = firebaseUser.getIdToken(true).await()
            val token = tokenResult.token ?: return Result.failure(Exception("Не удалось получить JWT токен"))

            val userDto = apiService.syncUser(
                token = token,
                request = CreateUserRequest(
                    firebaseUid = firebaseUser.uid,
                    email = email,
                    name = name
                )
            )
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFirebaseUser(): Result<Unit> {
        return try {
            firebaseAuth.currentUser?.delete()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFirebaseToken(): String? {
        return try {
            firebaseAuth.currentUser?.getIdToken(false)?.await()?.token
        } catch (e: Exception) {
            null
        }
    }

    override fun getCurrentUser(): User? {
        val firebaseUser = firebaseAuth.currentUser ?: return null
        return User(
            id = 0,
            firebaseUid = firebaseUser.uid,
            email = firebaseUser.email ?: "",
            name = firebaseUser.displayName
        )
    }

    override fun logout() {
        firebaseAuth.signOut()
    }
}