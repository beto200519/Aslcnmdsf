package com.example.proyecto.network

import com.example.proyecto.models.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // ============ AUTH ============
    @POST("api/Auth/LogIn")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @GET("api/Auth/GetSession")
    fun getSession(@Header("Authorization") token: String): Call<User>

    @POST("api/Auth/Create/User")
    fun createUser(@Body user: User): Call<User>

    // ============ CLIENT ============
    @GET("api/Client/Get/Clientes")
    fun getClientes(@Header("Authorization") token: String): Call<List<Cliente>>

    // ✅ ESTÁ BIEN - genera: api/Client/Get/Cliente0001
    @GET("api/Client/Get/Cliente{clave}")
    fun getCliente(
        @Header("Authorization") token: String,
        @Path("clave") clave: String
    ): Call<Cliente>

    @POST("api/Client/Create/Cliente")
    fun createCliente(
        @Header("Authorization") token: String,
        @Body cliente: ClienteDTO
    ): Call<Cliente>

    @PUT("api/Client/Update/Cliente")
    fun updateCliente(
        @Header("Authorization") token: String,
        @Body cliente: ClienteDTO
    ): Call<Cliente>

    @DELETE("api/Client/{clave}")
    fun deleteCliente(
        @Header("Authorization") token: String,
        @Path("clave") clave: String
    ): Call<Cliente>
}