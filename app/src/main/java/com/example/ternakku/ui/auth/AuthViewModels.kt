package com.example.ternakku.ui.auth

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.launch

class LoginViewModel(private val repo: AuthRepository) : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isLoading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var loggedIn by mutableStateOf(false); private set

    fun login() {
        error = when {
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            password.isBlank() -> "Password wajib diisi"
            else -> null
        }
        if (error != null) return

        viewModelScope.launch {
            isLoading = true
            when (val r = repo.login(email.trim(), password)) {
                is Resource.Success -> loggedIn = true
                is Resource.Error -> error = r.message
            }
            isLoading = false
        }
    }
}

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {
    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isLoading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    // Email yang BENAR-BENAR tersimpan di server (server menjalankan normalizeEmail)
    var registeredEmail by mutableStateOf<String?>(null); private set

    fun register() {
        error = when {
            username.trim().length < 3 -> "Username minimal 3 karakter"
            username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (error != null) return

        viewModelScope.launch {
            isLoading = true
            when (val r = repo.register(username.trim(), email.trim(), password)) {
                is Resource.Success -> registeredEmail = r.data.data?.email ?: email.trim()
                is Resource.Error -> error = r.message
            }
            isLoading = false
        }
    }
}
