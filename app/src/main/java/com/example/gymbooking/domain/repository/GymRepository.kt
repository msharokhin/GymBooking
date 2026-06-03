package com.example.gymbooking.domain.repository

import com.example.gymbooking.domain.model.Booking
import com.example.gymbooking.domain.model.Training

interface GymRepository {
    suspend fun getTrainings(): Result<List<Training>>
    suspend fun bookTraining(trainingId: Int): Result<Booking>
    suspend fun getMyBookings(): Result<List<Booking>>
    suspend fun deleteTraining(trainingId: Int): Result<Unit>
    suspend fun cancelBooking(bookingId: Int): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>  // 🔥 ДОБАВЬТЕ ЭТУ СТРОКУ
}