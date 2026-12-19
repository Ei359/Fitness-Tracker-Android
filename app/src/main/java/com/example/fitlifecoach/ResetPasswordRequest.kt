package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName


data class ResetPasswordRequest(

    val email: String,

    @SerializedName("reset_token")
    val resetToken: String,

    @SerializedName("new_password")
    val newPassword: String
)