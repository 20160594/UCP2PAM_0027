@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import java.time.LocalDate

@Composable
fun HewanFormScreen(
    onBack: () -> Unit,
    onSessionExpired: () -> Unit,
    vm: HewanFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(vm.saved) { if (vm.saved) onBack() }
    LaunchedEffect(vm.sessionExpired) { if (vm.sessionExpired) onSessionExpired() }

    if (showPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { vm.tanggalLahir = LocalDate.ofEpochDay(it / 86_400_000L).toString() }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Batal") } }
        ) { DatePicker(state = state) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (vm.isEdit) "Ubah Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (vm.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())

            OutlinedTextField(
                value = vm.nama, onValueChange = { vm.nama = it }, label = { Text("Nama") },
                isError = "nama" in vm.errors, supportingText = { vm.errors["nama"]?.let { Text(it) } },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.jenis, onValueChange = { vm.jenis = it }, label = { Text("Jenis (mis. Sapi, Kambing)") },
                isError = "jenis" in vm.errors, supportingText = { vm.errors["jenis"]?.let { Text(it) } },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.tanggalLahir, onValueChange = {}, readOnly = true,
                label = { Text("Tanggal lahir (opsional)") },
                isError = "tanggal" in vm.errors, supportingText = { vm.errors["tanggal"]?.let { Text(it) } },
                trailingIcon = { IconButton(onClick = { showPicker = true }) { Icon(Icons.Default.DateRange, "Pilih tanggal") } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.harga, onValueChange = { v -> vm.harga = v.filter { it.isDigit() } },
                label = { Text("Harga (Rp)") },
                isError = "harga" in vm.errors, supportingText = { vm.errors["harga"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("tersedia", "terjual").forEach { s ->
                    FilterChip(selected = vm.status == s, onClick = { vm.status = s }, label = { Text(s) })
                }
            }

            vm.serverError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(onClick = vm::save, enabled = !vm.isLoading, modifier = Modifier.fillMaxWidth()) {
                Text(if (vm.isEdit) "Simpan Perubahan" else "Simpan")
            }
        }
    }
}
