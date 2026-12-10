package com.example.ucp2pam.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.ui.hewan.HewanDetailScreen
import com.example.ucp2pam.ui.hewan.HewanFormScreen
import com.example.ucp2pam.ui.hewan.HewanListScreen
import com.example.ucp2pam.ui.login.LoginScreen
import com.example.ucp2pam.ui.login.LoginViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Daftar rute
object Routes {
    const val LOGIN = "login"
    const val HEWAN_LIST = "hewan_list"
    const val HEWAN_DETAIL = "hewan_detail/{id}"
    const val HEWAN_FORM = "hewan_form?id={id}"

    fun detail(id: Int) = "hewan_detail/$id"
    fun form(id: Int? = null) = if (id == null) "hewan_form" else "hewan_form?id=$id"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()

    // Cek token: kalau sudah login sebelumnya, langsung ke daftar hewan
    var startDestination by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val token = tokenManager.getToken().first()
        startDestination = if (token.isNullOrBlank()) Routes.LOGIN else Routes.HEWAN_LIST
    }

    if (startDestination == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(navController = navController, startDestination = startDestination!!) {

        // ===== LOGIN =====
        composable(Routes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel()
            val uiState by loginViewModel.uiState.collectAsState()

            LaunchedEffect(uiState.isLoginSuccess) {
                if (uiState.isLoginSuccess) {
                    loginViewModel.resetState()
                    navController.navigate(Routes.HEWAN_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true } // tidak bisa back ke login
                    }
                }
            }

            LoginScreen(
                uiState = uiState,
                onLogin = { email, password -> loginViewModel.login(email, password) }
            )
        }

        // ===== DAFTAR HEWAN =====
        composable(Routes.HEWAN_LIST) {
            HewanListScreen(
                onAddClick = { navController.navigate(Routes.form()) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = {
                    scope.launch {
                        tokenManager.clearToken()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }
            )
        }

        // ===== DETAIL HEWAN =====
        composable(
            route = Routes.HEWAN_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            HewanDetailScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onEditClick = { hewanId -> navController.navigate(Routes.form(hewanId)) }
            )
        }

        // ===== FORM TAMBAH / EDIT =====
        composable(
            route = Routes.HEWAN_FORM,
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1          // -1 artinya mode tambah
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            HewanFormScreen(
                hewanId = if (id == -1) null else id,
                onBack = { navController.popBackStack() }
            )
        }
    }
}