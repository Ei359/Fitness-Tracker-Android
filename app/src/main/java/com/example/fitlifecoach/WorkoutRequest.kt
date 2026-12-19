package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName

data class WorkoutRequest(

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("workout_name")
    val workoutName: String,

    @SerializedName("workout_type")
    val workoutType: String,

    @SerializedName("duration_minutes")
    val durationMinutes: Int,

    @SerializedName("calories_burned")
    val caloriesBurned: Int,

    @SerializedName("difficulty")
    val difficulty: String,

    @SerializedName("distance_km")
    val distanceKm: Double = 0.0
)