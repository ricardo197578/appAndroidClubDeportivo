package com.clubdeportivoapp.ui.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.clubdeportivoapp.data.local.entities.UsuarioEntity

@Composable
fun LoginScreen(
    onLogged: (UsuarioEntity) -> Unit,   // 🔹 ahora devuelve el usuario logueado
    vm: LoginViewModel = hiltViewModel()
) {
    // Escuchar cambios en el usuario logueado
    val usuarioLogueado by vm.usuarioLogueado.collectAsState()

    LaunchedEffect(usuarioLogueado) {
        usuarioLogueado?.let { onLogged(it) }
    }

    Column(Modifier.padding(16.dp)) {
        Text("Ingresar", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = vm.user.value,
            onValueChange = { vm.user.value = it },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.pass.value,
            onValueChange = { vm.pass.value = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { vm.doLogin() },
            enabled = !vm.loading.value
        ) {
            Text(if (vm.loading.value) "Ingresando..." else "Entrar")
        }

        vm.error.value?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Admin por defecto: admin / admin",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

