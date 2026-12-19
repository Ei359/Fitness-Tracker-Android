package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName


data class GetProfileResponse(

    val success: Boolean = false,

    val message: String = "",

    val user: GetProfileUser? = null
)


data class GetProfileUser(

    val id: Int = 0,

    @SerializedName("full_name")
    val fullName: String = "",

    val email: String = "",

    @SerializedName("height_cm")
    val heightCm: Int? = null,

    @SerializedName("weight_kg")
    val weightKg: Float? = null,

    @SerializedName("fitness_goal")
    val fitnessGoal: String? = null
)
