package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName


data class ForgotPasswordResponse(

    val success: Boolean = false,

    val message: String = "",

    @SerializedName("debug_otp")
    val debugOtp: String? = null
)