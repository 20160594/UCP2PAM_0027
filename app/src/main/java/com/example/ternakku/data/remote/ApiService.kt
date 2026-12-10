package com.example.ternakku.data.remote

import com.example.ternakku.data.model.*
import retrofit2.http.*

interface ApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    // Semua endpoint /hewan butuh header Authorization: Bearer <token>
    @GET("api/v1/hewan")
    suspend fun getAllHewan(): ApiResponse<List<Hewan>>

    @GET("api/v1/hewan/{id}")
    suspend fun getHewan(@Path("id") id: Int): ApiResponse<Hewan>

    @POST("api/v1/hewan")
    suspend fun createHewan(@Body body: HewanRequest): ApiResponse<Hewan>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): ApiResponse<Hewan>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): MessageResponse
}
