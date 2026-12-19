package com.example.fitlifecoach

data class WorkoutHistoryResponse(

    val success: Boolean,

    val message: String,

    val workouts: List<WorkoutHistoryItem>
)