package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName

data class WorkoutHistoryItem(

    @SerializedName("session_id")
    val sessionId: Int,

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

    val difficulty: String,

    @SerializedName("distance_km")
    val distanceKm: Double,

    @SerializedName("completed_at")
    val completedAt: String
)