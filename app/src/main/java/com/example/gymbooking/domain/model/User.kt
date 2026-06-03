package com.example.gymbooking.domain.model

data class User(
    val id: Int,
    val firebaseUid: String,
    val email: String,
    val name: String?
)