package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName


data class VerifyOtpResponse(

    val success: Boolean = false,

    val message: String = "",

    @SerializedName("reset_token")
    val resetToken: String? = null
)