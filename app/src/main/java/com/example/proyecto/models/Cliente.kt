package com.example.proyecto.models

data class Cliente(
    val clave: String,
    val nombre: String,
    val edad: Int,
    val fecha_Nacimiento: String
)

data class ClienteDTO(
    val clave: String,
    val nombre: String,
    val edad: Int,
    val fecha_Nacimiento: String
)