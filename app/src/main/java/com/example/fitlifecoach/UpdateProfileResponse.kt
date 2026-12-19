package com.example.fitlifecoach


data class UpdateProfileResponse(

    val success: Boolean = false,

    val message: String = "",

    val user: UpdatedProfileUser? = null
)


data class UpdatedProfileUser(

    val id: Int = 0,

    val full_name: String = "",

    val email: String = "",

    val height_cm: Int? = null,

    val weight_kg: Float? = null,

    val fitness_goal: String? = null
)