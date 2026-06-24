package com.example.proyecto.models

data class LoginRequest(
    val UserName: String,
    val Password: String
)

data class LoginResponse(
    val token: String
)

data class User(
    val UserName: String,
    val Password: String? = null
)