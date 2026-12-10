package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ErrorBody
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>() {
        // Backend memakai 401 (token tidak ada) dan 403 (token tidak valid/kadaluarsa)
        val isAuthError get() = code == 401 || code == 403
    }
}

private fun parseError(e: HttpException): String {
    val raw = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
    val body = try { Gson().fromJson(raw, ErrorBody::class.java) } catch (_: Exception) { null }
    val fromList = body?.errors?.mapNotNull { it.msg }?.joinToString("\n")
    return when {
        !fromList.isNullOrBlank() -> fromList
        !body?.message.isNullOrBlank() -> body!!.message!!
        else -> "Terjadi kesalahan (${e.code()})"
    }
}

suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> = try {
    Resource.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    Resource.Error(parseError(e), e.code())
} catch (e: IOException) {
    Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi & alamat BASE_URL.")
} catch (e: Exception) {
    Resource.Error(e.message ?: "Terjadi kesalahan tak terduga")
}
