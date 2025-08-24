/*
VencimientosScreen.kt
Muestra la fecha y la lista. Cada tarjeta trae botón “Registrar pago”.
Usa Scaffold + SnackbarHost para mostrar “Pago registrado” con acción Deshacer → llama a vm.deshacerPago().
 */

package com.clubdeportivoapp.ui.reportes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.clubdeportivoapp.data.local.MetodoPago
import com.clubdeportivoapp.data.local.entities.SocioEntity
import java.time.LocalDate

@Composable
fun VencimientosScreen(vm: VencimientosViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { vm.cargar(LocalDate.now()) }

    val fecha by vm.fecha.collectAsState()
    val socios by vm.socios.collectAsState()
    val error by vm.errorMsg.collectAsState()
    val ultimoPago by vm.ultimoPago.collectAsState()

    val snackbarHost = remember { SnackbarHostState() }
    var paying by remember { mutableStateOf<SocioEntity?>(null) }

    // Cuando hay un pago realizado, mostramos Snackbar con "Deshacer"
    LaunchedEffect(ultimoPago) {
        ultimoPago?.let {
            val result = snackbarHost.showSnackbar(
                message = "Pago registrado",
                actionLabel = "Deshacer",
                withDismissAction = true,
               // duration = SnackbarDuration.Short
                duration = SnackbarDuration.Long   // ← más tiempo en pantalla
            )
            if (result == SnackbarResult.ActionPerformed) {
                vm.deshacerPago()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {
            Text("Vencimientos del día: $fecha", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))

            error?.let {
                Text(text = "Error: $it", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

            if (socios.isEmpty()) {
                Text("No hay socios con vencimiento hoy.")
            } else {
                LazyColumn {
                    items(socios, key = { it.id }) { s ->
                        SocioCard(s) { paying = s } // abre diálogo
                    }
                }
            }
        }
    }

    // Diálogo de pago (monto + método)
    paying?.let { socio ->
        PagoDialog(
            socio = socio,
            onDismiss = { paying = null },
            onConfirm = { monto, metodo ->
                vm.registrarPago(socio, monto, metodo)
                paying = null
            }
        )
    }
}

@Composable
private fun SocioCard(
    s: SocioEntity,
    onPagar: () -> Unit
) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("${s.persona.apellido}, ${s.persona.nombre}")
            Text("Nro Socio: ${s.nroSocio}")
            Text("Vence: ${s.fechaVencimientoCuota}")
            Spacer(Modifier.height(6.dp))
            Button(onClick = onPagar) { Text("Registrar pago") }
        }
    }
}

@Composable
private fun PagoDialog(
    socio: SocioEntity,
    onDismiss: () -> Unit,
    onConfirm: (Double, MetodoPago) -> Unit
) {
    var montoText by rememberSaveable { mutableStateOf("10000") }
    var metodo by rememberSaveable { mutableStateOf(MetodoPago.EFECTIVO) }
    var menuOpen by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar pago") },
        text = {
            Column {
                Text("Socio: ${socio.persona.apellido}, ${socio.persona.nombre}")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = montoText,
                    onValueChange = { input ->
                        montoText = input.filter { it.isDigit() || it == '.' || it == ',' }
                    },
                    label = { Text("Monto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Método de pago")
                Spacer(Modifier.height(4.dp))
                Box {
                    Button(onClick = { menuOpen = true }) {
                        Text("Método: ${metodo.name}")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        MetodoPago.values().forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.name) },
                                onClick = {
                                    metodo = m
                                    menuOpen = false
                                }
                            )
                        }
                    }
                }
                localError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text("Error: $it", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val monto = montoText.replace(',', '.').toDoubleOrNull()
                if (monto == null || monto <= 0.0) {
                    localError = "Monto inválido"
                } else onConfirm(monto, metodo)
            }) { Text("Registrar") }
        },
        dismissButton = {
            TextButton(onDismiss) { Text("Cancelar") }
        }
    )
}


