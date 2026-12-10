package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2pam.ui.navigation.AppNavigation
import com.example.ucp2pam.ui.theme.UCP2PAMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UCP2PAMTheme {
                AppNavigation()
            }
        }
    }
}