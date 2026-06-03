package com.example.gymbooking.data.remote.dto

import com.example.gymbooking.domain.model.User
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int = 0,           // значение по умолчанию
    val firebaseUid: String = "",  // значение по умолчанию
    val email: String = "",    // значение по умолчанию
    val name: String? = null   // значение по умолчанию
)

fun UserDto.toDomain() = User(
    id = id,
    firebaseUid = firebaseUid,
    email = email,
    name = name
)