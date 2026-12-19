package com.example.fitlifecoach

data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val user: User?
)