package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName


data class UpdateProfileRequest(

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("full_name")
    val fullName: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("height_cm")
    val heightCm: Int?,

    @SerializedName("weight_kg")
    val weightKg: Float?,

    @SerializedName("fitness_goal")
    val fitnessGoal: String?
)