package com.example.ucp2pam.ui.hewan

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,                 // null = tambah, ada isi = edit
    onBack: () -> Unit,
    viewModel: HewanViewModel = viewModel()
) {
    val state by viewModel.formState.collectAsState()
    val message by viewModel.message.collectAsState()
    val context = LocalContext.current
    val isEdit = hewanId != null

    // Siapkan form: kosong untuk tambah, isi data lama untuk edit
    LaunchedEffect(hewanId) {
        if (hewanId == null) viewModel.resetForm() else viewModel.loadForm(hewanId)
    }

    // Kalau berhasil simpan -> tampilkan pesan & kembali
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, message ?: "Berhasil disimpan", Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Kembali") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.nama,
                onValueChange = viewModel::onNamaChange,
                label = { Text("Nama hewan *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.jenis,
                onValueChange = viewModel::onJenisChange,
                label = { Text("Jenis (mis. Sapi, Kambing) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.tanggalLahir,
                onValueChange = viewModel::onTanggalChange,
                label = { Text("Tanggal lahir") },
                placeholder = { Text("YYYY-MM-DD, contoh 2025-03-17") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.harga,
                onValueChange = viewModel::onHargaChange,
                label = { Text("Harga (Rp) *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.titleSmall)
            Row {
                listOf("tersedia", "terjual").forEach { opsi ->
                    Row(
                        modifier = Modifier
                            .selectable(
                                selected = state.status == opsi,
                                onClick = { viewModel.onStatusChange(opsi) }
                            )
                            .padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.status == opsi,
                            onClick = { viewModel.onStatusChange(opsi) }
                        )
                        Text(opsi.replaceFirstChar { it.uppercase() })
                    }
                }
            }

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.simpan(hewanId) },
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEdit) "Simpan Perubahan" else "Tambah Hewan")
                }
            }
        }
    }
}