package com.example.gymbooking.data.remote.dto

import com.example.gymbooking.domain.model.Training
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TrainingDto(
    val id: Int,
    @SerialName("gymName") val gymName: String,
    @SerialName("trainerName") val trainerName: String,
    @SerialName("dateTime") val dateTime: String,
    val capacity: Int,
    @SerialName("availableSlots") val availableSlots: Int? = null // Сделали nullable с защитой!
)

fun TrainingDto.toDomain(): Training {
    return Training(
        id = this.id,
        gymName = this.gymName,
        trainerName = this.trainerName,
        dateTime = this.dateTime,
        capacity = this.capacity,
        // Защита: если с бэкенда прилетит пустое поле свободных мест, приравниваем его к capacity!
        availableSlots = this.availableSlots ?: this.capacity
    )
}

