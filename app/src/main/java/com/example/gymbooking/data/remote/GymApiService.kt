package com.example.gymbooking.data.remote

import com.example.gymbooking.data.remote.dto.*
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.call.*
import io.ktor.http.*

class GymApiService(private val client: HttpClient) {

    private val baseUrl = "http://10.0.2.2:8080"

    suspend fun getTrainings(): List<TrainingDto> {
        return client.get("$baseUrl/trainings").body()
    }

    suspend fun syncUser(token: String, request: CreateUserRequest): UserDto {
        return client.post("$baseUrl/users/sync") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody(request)
        }.body()
    }

    suspend fun bookTraining(token: String, trainingId: Int): BookingDto {
        return client.post("$baseUrl/bookings") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody(CreateBookingRequest(trainingId))
        }.body()
    }

    suspend fun getMyBookings(token: String): List<BookingDto> {
        return client.get("$baseUrl/bookings/my") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }

    // 🔥 ИСПРАВЛЕНО: используем POST как на сервере
    suspend fun deleteTraining(token: String, trainingId: Int): Boolean {
        val response = client.post("$baseUrl/trainings/delete/$trainingId") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return response.status == HttpStatusCode.OK
    }

    // 🔥 ИСПРАВЛЕНО: используем POST как на сервере
    suspend fun cancelBooking(token: String, bookingId: Int): Boolean {
        val response = client.post("$baseUrl/bookings/cancel/$bookingId") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return response.status == HttpStatusCode.OK
    }

    // 🔥 НОВЫЙ МЕТОД УДАЛЕНИЯ АККАУНТА
    suspend fun deleteAccount(token: String): Boolean {
        val response = client.delete("$baseUrl/users/me") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return response.status == HttpStatusCode.OK
    }
}