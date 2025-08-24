/*
Formulario (TextFields + botón Guardar). Usa hiltViewModel() → llama a vm.crearSocio() y, al éxito, ejecuta onDone() para volver.
 */

package com.clubdeportivoapp.ui.socios

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AltaSocioScreen(
    onDone: (Long) -> Unit,
    vm: AltaSocioViewModel = hiltViewModel()
) {
    val scroll = rememberScrollState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Alta de Socio") }) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(

                    onClick = { vm.crearSocio() },
                    enabled = !vm.creando.value,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) { Text(if (vm.creando.value) "Creando..." else "Guardar") }
            }
        }

    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(scroll)
                .imePadding()
                .padding(16.dp)

        ) {
            //campos del formulario
            OutlinedTextField(vm.nombre.value, { vm.nombre.value = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.apellido.value, { vm.apellido.value = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.dni.value, { vm.dni.value = it.filter { ch -> ch.isDigit() } }, label = { Text("DNI") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.direccion.value, { vm.direccion.value = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.telefono.value, { vm.telefono.value = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.email.value, { vm.email.value = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.fechaNacText.value, { vm.fechaNacText.value = it }, label = { Text("Fecha nac. (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.aptoEmisionText.value, { vm.aptoEmisionText.value = it }, label = { Text("Apto emisión (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.aptoVencText.value, { vm.aptoVencText.value = it }, label = { Text("Apto venc. (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.medico.value, { vm.medico.value = it }, label = { Text("Médico") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.observaciones.value, { vm.observaciones.value = it }, label = { Text("Observaciones") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.montoCuotaText.value,
                onValueChange = { input -> vm.montoCuotaText.value = input.filter { it.isDigit() } },
                label = { Text("Monto cuota inicial") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { vm.crearSocio() },
                enabled = !vm.creando.value,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (vm.creando.value) "Creando..." else "Guardar")
            }

            Spacer(Modifier.height(8.dp))
            vm.errorMsg.value?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
            vm.socioIdCreado.value?.let { id ->
                Text("¡Socio creado! ID=$id")
                LaunchedEffect(id) { onDone(id) }
            }

            // margen extra por si el teclado está abierto
            Spacer(Modifier.height(24.dp))
        }
    }
}
