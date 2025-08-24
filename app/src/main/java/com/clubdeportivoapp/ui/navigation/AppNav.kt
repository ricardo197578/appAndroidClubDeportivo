package com.clubdeportivoapp.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.clubdeportivoapp.data.session.SessionManager
import com.clubdeportivoapp.ui.login.LoginScreen
import com.clubdeportivoapp.ui.reportes.VencimientosScreen
import com.clubdeportivoapp.ui.socios.AltaSocioScreen
import com.clubdeportivoapp.ui.login.LogoutViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Navegación principal de la app.
 * - Si hay sesión activa → abre "home".
 * - Si no hay sesión activa → abre "login".
 * - Si viene de notificación → usa startDestination.
 */
@Composable
fun AppNav(
    sessionManager: SessionManager,
    startDestination: String = "login"
) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()

    // 🔹 Observar si hay usuario logueado en DataStore
    var initial by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        sessionManager.currentUser.collectLatest { u ->
            initial = when {
                u != null -> "home"         // si hay usuario activo → home
                else -> "login"             // si no hay usuario → login
            }
        }
    }

    // Si todavía no sabemos la sesión → pantalla vacía
    if (initial == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // 🔹 Si vino desde notificación, respetamos startDestination
    val realStart = if (startDestination != "home" && startDestination != "login") {
        startDestination
    } else {
        initial!!
    }

    NavHost(navController = nav, startDestination = realStart) {
        composable("login") {
            LoginScreen(onLogged = {
                nav.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }

        composable("home") {
            HomeScreen(
                onAltaSocio = { nav.navigate("alta_socio") },
                onVencimientos = { nav.navigate("vencimientos") }
            )
        }

        composable("alta_socio") { AltaSocioScreen(onDone = { /* ... */ }) }
        composable("vencimientos") { VencimientosScreen() }
    }
}

@Composable
private fun HomeScreen(
    onAltaSocio: () -> Unit,
    onVencimientos: () -> Unit,
    logout: LogoutViewModel = hiltViewModel()
) {
    Column(Modifier.padding(16.dp)) {
        Text("Sistema Club", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        Button(onClick = onAltaSocio) { Text("Alta de Socio") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onVencimientos) { Text("Vencimientos de hoy") }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { logout.doLogout() }) { Text("Salir") }
    }
}




