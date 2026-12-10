package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService

class AuthRepository(private val api: ApiService, private val tokenManager: TokenManager) {
    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val r = safeApiCall { api.login(LoginRequest(email, password)) }
        if (r is Resource.Success) tokenManager.save(r.data.token, r.data.user?.username)
        return r
    }

    suspend fun register(username: String, email: String, password: String) =
        safeApiCall { api.register(RegisterRequest(username, email, password)) }

    suspend fun logout() = tokenManager.clear()
}

class HewanRepository(private val api: ApiService) {
    suspend fun getAll() = safeApiCall { api.getAllHewan().data.orEmpty() }

    suspend fun getById(id: Int) = safeApiCall {
        api.getHewan(id).data ?: throw IllegalStateException("Data tidak ditemukan")
    }

    suspend fun create(body: HewanRequest) = safeApiCall {
        api.createHewan(body).data ?: throw IllegalStateException("Respons kosong")
    }

    suspend fun update(id: Int, body: HewanRequest) = safeApiCall {
        api.updateHewan(id, body).data ?: throw IllegalStateException("Respons kosong")
    }

    suspend fun delete(id: Int) = safeApiCall { api.deleteHewan(id).message.orEmpty() }
}
