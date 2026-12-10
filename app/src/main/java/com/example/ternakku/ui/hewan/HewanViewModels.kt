package com.example.ternakku.ui.hewan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.launch
import java.time.LocalDate

// ===================== LIST + SEARCH + DELETE =====================
sealed interface ListUiState {
    object Loading : ListUiState
    data class Success(val items: List<Hewan>) : ListUiState
    data class Error(val message: String) : ListUiState
}

class HewanListViewModel(
    private val repo: HewanRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    var state by mutableStateOf<ListUiState>(ListUiState.Loading); private set
    var query by mutableStateOf("")            // Search (dilakukan di sisi klien)
    var message by mutableStateOf<String?>(null)
    var sessionExpired by mutableStateOf(false); private set

    fun load() {
        viewModelScope.launch {
            if (state !is ListUiState.Success) state = ListUiState.Loading
            when (val r = repo.getAll()) {
                is Resource.Success -> state = ListUiState.Success(r.data)
                is Resource.Error -> {
                    if (r.isAuthError) expireSession() else state = ListUiState.Error(r.message)
                }
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is Resource.Success -> { message = r.data.ifBlank { "Data dihapus" }; load() }
                is Resource.Error -> if (r.isAuthError) expireSession() else message = r.message
            }
        }
    }

    fun filtered(items: List<Hewan>): List<Hewan> {
        val q = query.trim()
        if (q.isEmpty()) return items
        return items.filter {
            it.nama.contains(q, ignoreCase = true) ||
                it.jenis.contains(q, ignoreCase = true) ||
                it.status.contains(q, ignoreCase = true)
        }
    }

    fun logout() = viewModelScope.launch { authRepo.logout(); sessionExpired = true }

    private fun expireSession() = viewModelScope.launch { authRepo.logout(); sessionExpired = true }
}

// ===================== FORM (CREATE / UPDATE) =====================
class HewanFormViewModel(
    private val repo: HewanRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val id: Int = savedStateHandle.get<Int>("id") ?: -1
    val isEdit get() = id != -1

    var nama by mutableStateOf("")
    var jenis by mutableStateOf("")
    var tanggalLahir by mutableStateOf("")     // format yyyy-MM-dd, boleh kosong
    var harga by mutableStateOf("")
    var status by mutableStateOf("tersedia")   // tersedia | terjual

    var errors by mutableStateOf<Map<String, String>>(emptyMap()); private set
    var serverError by mutableStateOf<String?>(null); private set
    var isLoading by mutableStateOf(false); private set
    var saved by mutableStateOf(false); private set
    var sessionExpired by mutableStateOf(false); private set

    init { if (isEdit) loadExisting() }

    private fun loadExisting() {
        viewModelScope.launch {
            isLoading = true
            when (val r = repo.getById(id)) {
                is Resource.Success -> r.data.let {
                    nama = it.nama; jenis = it.jenis
                    tanggalLahir = it.tanggalLahir.orEmpty(); harga = it.harga.toString(); status = it.status
                }
                is Resource.Error -> if (r.isAuthError) sessionExpired = true else serverError = r.message
            }
            isLoading = false
        }
    }

    // Backend TIDAK memasang validasi di route hewan, jadi validasi dilakukan di sini.
    private fun validate(): Boolean {
        val e = mutableMapOf<String, String>()
        if (nama.isBlank()) e["nama"] = "Nama wajib diisi"
        if (jenis.isBlank()) e["jenis"] = "Jenis wajib diisi"
        val h = harga.toLongOrNull()
        when {
            h == null -> e["harga"] = "Harga harus berupa angka"
            h <= 0 -> e["harga"] = "Harga harus lebih dari 0"
            h > Int.MAX_VALUE -> e["harga"] = "Harga terlalu besar (maks 2.147.483.647)"
        }
        if (tanggalLahir.isNotBlank()) {
            val ok = runCatching { LocalDate.parse(tanggalLahir) }.isSuccess
            if (!ok) e["tanggal"] = "Format tanggal harus yyyy-MM-dd"
        }
        errors = e
        return e.isEmpty()
    }

    fun save() {
        serverError = null
        if (!validate()) return
        val body = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.ifBlank { null },
            harga = harga.toInt(),
            status = status
        )
        viewModelScope.launch {
            isLoading = true
            val r = if (isEdit) repo.update(id, body) else repo.create(body)
            when (r) {
                is Resource.Success -> saved = true
                is Resource.Error -> if (r.isAuthError) sessionExpired = true else serverError = r.message
            }
            isLoading = false
        }
    }
}
