package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.ui.login.LoginScreen
import com.example.ucp2pam.ui.login.LoginViewModel
import com.example.ucp2pam.ui.theme.UCP2PAMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UCP2PAMTheme {
                val loginViewModel: LoginViewModel = viewModel()
                val uiState by loginViewModel.uiState.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (uiState.isLoginSuccess) {
                        Text(
                            text = "Login berhasil!",
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        LoginScreen(
                            uiState = uiState,
                            onLogin = { email, password ->
                                loginViewModel.login(email, password)
                            }
                        )
                    }
                }
            }
        }
    }
}