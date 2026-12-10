package com.example.ternakku.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider

@Composable
private fun LoadingButton(text: String, loading: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text(text)
    }
}

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onRegister: () -> Unit,
    vm: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    LaunchedEffect(vm.loggedIn) { if (vm.loggedIn) onLoggedIn() }

    Column(
        Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text("TernakKU", style = MaterialTheme.typography.headlineLarge)
        Text("Masuk untuk mengelola data ternak", style = MaterialTheme.typography.bodyMedium)

        OutlinedTextField(
            value = vm.email, onValueChange = { vm.email = it }, label = { Text("Email") },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        OutlinedTextField(
            value = vm.password, onValueChange = { vm.password = it }, label = { Text("Password") },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        LoadingButton("Masuk", vm.isLoading, vm::login)
        TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Belum punya akun? Daftar")
        }
    }
}

@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit,
    vm: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    vm.registeredEmail?.let { stored ->
        AlertDialog(
            onDismissRequest = onBackToLogin,
            title = { Text("Registrasi berhasil") },
            text = { Text("Silakan login menggunakan email:\n$stored") },
            confirmButton = { TextButton(onClick = onBackToLogin) { Text("Ke halaman login") } }
        )
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text("Buat Akun", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = vm.username, onValueChange = { vm.username = it }, label = { Text("Username") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.email, onValueChange = { vm.email = it }, label = { Text("Email") },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        OutlinedTextField(
            value = vm.password, onValueChange = { vm.password = it },
            label = { Text("Password (min. 8 karakter)") },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        LoadingButton("Daftar", vm.isLoading, vm::register)
        TextButton(onClick = onBackToLogin, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Sudah punya akun? Masuk")
        }
    }
}
