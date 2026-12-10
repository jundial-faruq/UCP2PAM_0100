
package com.example.ucp2pam.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState(
                errorMessage = "Email dan password harus diisi"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)

            val result = authRepository.login(email, password)

            result.onSuccess { response ->
                try {
                    tokenManager.saveToken(response.token)

                    _uiState.value = LoginUiState(
                        isLoginSuccess = true
                    )
                } catch (e: Exception) {
                    _uiState.value = LoginUiState(
                        errorMessage = "Gagal menyimpan token"
                    )
                }
            }

            result.onFailure { error ->
                _uiState.value = LoginUiState(
                    errorMessage = error.message ?: "Login gagal"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState()
    }
}
