package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// ---------- AUTH ----------
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val username: String, val email: String, val password: String)

data class UserDto(val id: String?, val username: String?, val email: String? = null)

// POST /auth/login -> { message, token, user:{id, username} }  (token ada di level atas)
data class LoginResponse(val message: String?, val token: String, val user: UserDto?)

// POST /auth/register -> { message, data:{id, username, email, ...} }
data class RegisterResponse(val message: String?, val data: UserDto?)

// ---------- HEWAN ----------
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

// { success, message, data }
data class ApiResponse<T>(val success: Boolean = false, val message: String? = null, val data: T? = null)
// DELETE -> { success, message }
data class MessageResponse(val success: Boolean = false, val message: String? = null)

// Body error: { message } atau { success:false, errors:[{msg, path}] }
data class ErrorBody(val message: String?, val errors: List<FieldError>?)
data class FieldError(val msg: String?, val path: String?)
