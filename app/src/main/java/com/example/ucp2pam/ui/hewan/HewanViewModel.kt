package com.example.ucp2pam.ui.hewan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ===== STATE =====
data class HewanListUiState(
    val isLoading: Boolean = false,
    val data: List<Hewan> = emptyList(),
    val query: String = "",
    val errorMessage: String? = null
) {
    // Hasil pencarian: cocokkan nama, jenis, atau status
    val filtered: List<Hewan>
        get() = if (query.isBlank()) data else data.filter {
            it.nama.contains(query, ignoreCase = true) ||
                    it.jenis.contains(query, ignoreCase = true) ||
                    it.status.contains(query, ignoreCase = true)
        }
}

data class HewanDetailUiState(
    val isLoading: Boolean = false,
    val hewan: Hewan? = null,
    val errorMessage: String? = null
)

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",   // format YYYY-MM-DD
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class HewanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HewanRepository(TokenManager(application))

    private val _listState = MutableStateFlow(HewanListUiState())
    val listState: StateFlow<HewanListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(HewanDetailUiState())
    val detailState: StateFlow<HewanDetailUiState> = _detailState.asStateFlow()

    private val _formState = MutableStateFlow(HewanFormUiState())
    val formState: StateFlow<HewanFormUiState> = _formState.asStateFlow()

    // Pesan singkat untuk Snackbar/Toast (hapus, simpan, dll)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // ===== LIST + SEARCH =====
    fun loadHewan() {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAll()
                .onSuccess { list ->
                    _listState.update { it.copy(isLoading = false, data = list) } // query tetap
                }
                .onFailure { e ->
                    _listState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun onSearchChange(q: String) = _listState.update { it.copy(query = q) }

    // ===== DETAIL =====
    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = HewanDetailUiState(isLoading = true)
            repository.getById(id)
                .onSuccess { h -> _detailState.value = HewanDetailUiState(hewan = h) }
                .onFailure { e -> _detailState.value = HewanDetailUiState(errorMessage = e.message) }
        }
    }

    fun deleteHewan(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.delete(id)
                .onSuccess { msg ->
                    _message.value = msg
                    loadHewan()
                    onDone()
                }
                .onFailure { e -> _message.value = e.message }
        }
    }

    // ===== FORM =====
    fun resetForm() { _formState.value = HewanFormUiState() }

    // Isi form dengan data lama (untuk edit)
    fun loadForm(id: Int) {
        viewModelScope.launch {
            _formState.value = HewanFormUiState(isLoading = true)
            repository.getById(id)
                .onSuccess { h ->
                    _formState.value = HewanFormUiState(
                        nama = h.nama,
                        jenis = h.jenis,
                        tanggalLahir = h.tanggalLahir ?: "",
                        harga = h.harga.toString(),
                        status = h.status
                    )
                }
                .onFailure { e -> _formState.value = HewanFormUiState(errorMessage = e.message) }
        }
    }

    fun onNamaChange(v: String) = _formState.update { it.copy(nama = v, errorMessage = null) }

    // Jenis: hanya huruf dan spasi yang diterima
    fun onJenisChange(v: String) = _formState.update {
        it.copy(jenis = v.filter { c -> c.isLetter() || c == ' ' }, errorMessage = null)
    }

    fun onTanggalChange(v: String) = _formState.update { it.copy(tanggalLahir = v, errorMessage = null) }

    // Harga: hanya angka yang diterima
    fun onHargaChange(v: String) = _formState.update {
        it.copy(harga = v.filter { c -> c.isDigit() }, errorMessage = null)
    }

    fun onStatusChange(v: String) = _formState.update { it.copy(status = v) }

    // id == null -> tambah, id != null -> edit
    fun simpan(id: Int? = null) {
        val f = _formState.value

        // Validasi di sisi aplikasi (backend tidak memasang validator)
        val error = when {
            f.nama.isBlank() -> "Nama hewan wajib diisi"
            f.jenis.isBlank() -> "Jenis hewan wajib diisi"
            !f.jenis.all { it.isLetter() || it == ' ' } -> "Jenis hewan hanya boleh berisi huruf"
            f.harga.isBlank() -> "Harga wajib diisi"
            (f.harga.toIntOrNull() ?: 0) <= 0 -> "Harga harus lebih dari 0"
            f.tanggalLahir.isNotBlank() &&
                    !Regex("""\d{4}-\d{2}-\d{2}""").matches(f.tanggalLahir) ->
                "Format tanggal harus YYYY-MM-DD"
            else -> null
        }
        if (error != null) {
            _formState.update { it.copy(errorMessage = error) }
            return
        }

        val request = HewanRequest(
            nama = f.nama.trim(),
            jenis = f.jenis.trim(),
            tanggalLahir = f.tanggalLahir.ifBlank { null },
            harga = f.harga.toInt(),
            status = f.status
        )

        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (id == null) repository.create(request)
            else repository.update(id, request)
            result
                .onSuccess { msg ->
                    _message.value = msg
                    _formState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                .onFailure { e ->
                    _formState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun clearMessage() { _message.value = null }
}