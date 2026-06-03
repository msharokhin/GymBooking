package com.example.gymbooking.di

import com.example.gymbooking.data.remote.GymApiService
import com.example.gymbooking.data.repository.AuthRepositoryImpl
import com.example.gymbooking.data.repository.GymRepositoryImpl
import com.example.gymbooking.domain.repository.AuthRepository
import com.example.gymbooking.domain.repository.GymRepository
import com.example.gymbooking.domain.usecase.*
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // 1. Настройка сетевого HTTP-клиента Ktor Client (одиночка)
    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
        }
    }

    // 2. Создаем API сервис для общения с Ktor-сервером
    single { GymApiService(get()) }

    // 3. Регистрируем автономные репозитории
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<GymRepository> { GymRepositoryImpl(get(), get()) }

    // 4. Регистрируем Use Case сценарии
    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { GetTrainingsUseCase(get()) }
    factory { BookTrainingUseCase(get()) }
    factory { GetMyBookingsUseCase(get()) }
    factory { DeleteTrainingUseCase(get()) }
    factory { CancelBookingUseCase(get()) }

    // 5. Регистрируем ViewModels через явное указание полных пакетов (убирает любые ошибки импортов)
    factory { com.example.gymbooking.presentation.auth.AuthViewModel(get(), get()) }
    factory { com.example.gymbooking.presentation.trainings.TrainingsViewModel(get(), get(), get()) }
    factory { com.example.gymbooking.presentation.bookings.BookingsViewModel(get()) }


}