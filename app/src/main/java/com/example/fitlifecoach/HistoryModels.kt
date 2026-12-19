package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName


// =========================================================
// COMPLETE HISTORY RESPONSE
// =========================================================

data class HistoryResponse(

    val success: Boolean,

    val message: String,

    val workouts:
    List<HistoryWorkoutItem> =
        emptyList(),

    val weights:
    List<HistoryWeightItem> =
        emptyList(),

    val steps:
    List<HistoryStepItem> =
        emptyList()
)


// =========================================================
// WORKOUT HISTORY ITEM
// =========================================================

data class HistoryWorkoutItem(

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


// =========================================================
// WEIGHT HISTORY ITEM
// =========================================================

data class HistoryWeightItem(

    @SerializedName("weight_id")
    val weightId: Int,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("weight_kg")
    val weightKg: Double,

    @SerializedName("client_timestamp")
    val clientTimestamp: Long,

    @SerializedName("recorded_at")
    val recordedAt: String
)


// =========================================================
// STEP HISTORY ITEM
// =========================================================

data class HistoryStepItem(

    @SerializedName("step_id")
    val stepId: Int,

    @SerializedName("user_id")
    val userId: Int,

    val steps: Int,

    @SerializedName("step_date")
    val stepDate: String
)


// =========================================================
// GENERAL SAVE / DELETE RESPONSE
// =========================================================

data class HistoryActionResponse(

    val success: Boolean,

    val message: String
)


// =========================================================
// SAVE WEIGHT REQUEST
// =========================================================

data class SaveWeightRequest(

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("weight_kg")
    val weightKg: Float,

    @SerializedName("client_timestamp")
    val clientTimestamp: Long
)


// =========================================================
// DELETE WEIGHT REQUEST
// =========================================================

data class DeleteWeightRequest(

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("client_timestamp")
    val clientTimestamp: Long
)


// =========================================================
// SAVE STEPS REQUEST
// =========================================================

data class SaveStepsRequest(

    @SerializedName("user_id")
    val userId: Int,

    val steps: Int,

    @SerializedName("step_date")
    val stepDate: String
)

data class DeleteHistoryRequest(

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("history_type")
    val historyType: String,

    @SerializedName("item_id")
    val itemId: Int
)