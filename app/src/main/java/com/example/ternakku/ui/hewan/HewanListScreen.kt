@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.AppViewModelProvider
import java.text.NumberFormat
import java.util.Locale

private fun rupiah(v: Int): String =
    NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }.format(v)

@Composable
fun HewanListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onLoggedOut: () -> Unit,
    vm: HewanListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Hewan?>(null) }

    // Muat ulang setiap layar ini tampil lagi (mis. setelah simpan di form)
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) vm.load() }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    LaunchedEffect(vm.sessionExpired) { if (vm.sessionExpired) onLoggedOut() }
    LaunchedEffect(vm.message) {
        vm.message?.let { snackbar.showSnackbar(it); vm.message = null }
    }

    toDelete?.let { h ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus data?") },
            text = { Text("${h.nama} akan dihapus permanen.") },
            confirmButton = { TextButton(onClick = { vm.delete(h.id); toDelete = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Hewan") },
                actions = {
                    IconButton(onClick = { vm.logout() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Keluar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = vm.query, onValueChange = { vm.query = it },
                label = { Text("Cari nama / jenis / status") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            when (val s = vm.state) {
                is ListUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                is ListUiState.Error -> Column(
                    Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = vm::load) { Text("Coba lagi") }
                }
                is ListUiState.Success -> {
                    val list = vm.filtered(s.items)
                    if (list.isEmpty()) {
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Text(if (vm.query.isBlank()) "Belum ada data" else "Tidak ada hasil")
                        }
                    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 80.dp)) {
                        items(list, key = { it.id }) { h ->
                            HewanCard(h, onEdit = { onEdit(h.id) }, onDelete = { toDelete = h })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(h: Hewan, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(h.nama, style = MaterialTheme.typography.titleMedium)
                Text("${h.jenis} • ${h.tanggalLahir ?: "tgl lahir -"}", style = MaterialTheme.typography.bodySmall)
                Text(rupiah(h.harga), style = MaterialTheme.typography.bodyLarge)
                AssistChip(onClick = {}, label = { Text(h.status) })
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Ubah") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Hapus") }
        }
    }
}
