package com.example.ucp2pam.ui.hewan

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    hewanId: Int,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    viewModel: HewanViewModel = viewModel()
) {
    val state by viewModel.detailState.collectAsState()
    val message by viewModel.message.collectAsState()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    // Muat ulang tiap kali layar tampil (termasuk setelah kembali dari edit)
    LaunchedEffect(hewanId) { viewModel.loadDetail(hewanId) }

    // Tampilkan pesan gagal hapus (kalau ada)
    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Hapus data?") },
            text = { Text("Data \"${state.hewan?.nama}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    viewModel.deleteHewan(hewanId) { onBack() }
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Kembali") }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                state.errorMessage != null -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.errorMessage ?: "", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.loadDetail(hewanId) }) { Text("Coba lagi") }
                }

                state.hewan != null -> {
                    val h = state.hewan!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        h.nama,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusChip(h.status)
                                }
                                HorizontalDivider()
                                InfoRow("Jenis", h.jenis)
                                InfoRow("Tanggal lahir", h.tanggalLahir ?: "-")
                                InfoRow("Harga", formatRupiah(h.harga))
                                InfoRow("ID", h.id.toString())
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        Button(
                            onClick = { onEditClick(h.id) },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) { Text("Edit") }

                        OutlinedButton(
                            onClick = { showDialog = true },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) { Text("Hapus") }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}