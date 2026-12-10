package com.example.ucp2pam.ui.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.data.model.Hewan
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(harga: Int): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
        .format(harga).replace(",00", "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: HewanViewModel = viewModel()
) {
    val state by viewModel.listState.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat data setiap kali layar ini tampil (termasuk saat kembali dari form)
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog TernakKU") },
                actions = {
                    IconButton(onClick = { viewModel.loadHewan() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                    TextButton(onClick = onLogout) { Text("Logout") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Tambah hewan")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ===== SEARCH =====
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text("Cari nama, jenis, atau status...") },
                singleLine = true,
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        TextButton(onClick = { viewModel.onSearchChange("") }) { Text("X") }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                    state.errorMessage != null -> Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.errorMessage ?: "", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.loadHewan() }) { Text("Coba lagi") }
                    }

                    state.data.isEmpty() -> Text(
                        "Belum ada data hewan.\nTekan + untuk menambah.",
                        modifier = Modifier.align(Alignment.Center)
                    )

                    state.filtered.isEmpty() -> Text(
                        "Tidak ada hewan yang cocok dengan \"${state.query}\"",
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.filtered, key = { it.id }) { hewan ->
                            HewanCard(hewan = hewan, onClick = { onItemClick(hewan.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(hewan.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(hewan.jenis, style = MaterialTheme.typography.bodyMedium)
                Text(formatRupiah(hewan.harga), style = MaterialTheme.typography.bodyMedium)
            }
            StatusChip(hewan.status)
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val warna = if (status == "tersedia") Color(0xFF2E7D32) else Color(0xFFC62828)
    Surface(
        color = warna.copy(alpha = 0.12f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            color = warna,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}