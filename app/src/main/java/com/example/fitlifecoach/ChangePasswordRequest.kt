package com.example.fitlifecoach

import com.google.gson.annotations.SerializedName


data class ChangePasswordRequest(

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("current_password")
    val currentPassword: String,

    @SerializedName("new_password")
    val newPassword: String
)