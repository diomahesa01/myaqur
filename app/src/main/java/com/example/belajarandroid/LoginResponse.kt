package com.example.belajarandroid

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String,
    @SerializedName("level")
    val level: String?, // Menangkap level (Admin, Santri_Pa, dll)
    @SerializedName("username")
    val username: String?
)
