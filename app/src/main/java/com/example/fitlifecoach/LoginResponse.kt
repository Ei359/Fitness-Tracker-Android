package com.example.fitlifecoach

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user: User?
)