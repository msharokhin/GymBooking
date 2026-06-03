package com.example.gymbooking.data.repository

import com.example.gymbooking.data.remote.GymApiService
import com.example.gymbooking.data.remote.dto.toDomain
import com.example.gymbooking.domain.model.Booking
import com.example.gymbooking.domain.model.Training
import com.example.gymbooking.domain.repository.AuthRepository
import com.example.gymbooking.domain.repository.GymRepository

class GymRepositoryImpl(
    private val apiService: GymApiService,
    private val authRepository: AuthRepository
) : GymRepository {

    private suspend fun getToken(): String {
        return authRepository.getFirebaseToken()
            ?: throw Exception("Пользователь не авторизован")
    }

    override suspend fun getTrainings(): Result<List<Training>> {
        return try {
            val trainings = apiService.getTrainings()
            Result.success(trainings.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun bookTraining(trainingId: Int): Result<Booking> {
        return try {
            val token = getToken()
            val booking = apiService.bookTraining(token, trainingId)
            Result.success(booking.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMyBookings(): Result<List<Booking>> {
        return try {
            val token = getToken()
            val bookings = apiService.getMyBookings(token)
            Result.success(bookings.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTraining(trainingId: Int): Result<Unit> {
        return try {
            val token = getToken()
            val success = apiService.deleteTraining(token, trainingId)
            if (success) Result.success(Unit)
            else Result.failure(Exception("Не удалось удалить тренировку"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelBooking(bookingId: Int): Result<Unit> {
        return try {
            val token = getToken()
            val success = apiService.cancelBooking(token, bookingId)
            if (success) Result.success(Unit)
            else Result.failure(Exception("Не удалось отменить запись"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAccount(): Result<Unit> {
        return try {
            val token = getToken()
            val success = apiService.deleteAccount(token)
            if (success) {
                authRepository.logout()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Не удалось удалить аккаунт"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}