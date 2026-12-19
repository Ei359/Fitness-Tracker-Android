package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName

data class WorkoutResponse(

    val success: Boolean,

    val message: String,

    @SerializedName("session_id")
    val sessionId: Int? = null
)