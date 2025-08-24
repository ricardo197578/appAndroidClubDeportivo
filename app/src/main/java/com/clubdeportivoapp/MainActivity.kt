package com.clubdeportivoapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.clubdeportivoapp.ui.navigation.AppNav
import com.clubdeportivoapp.ui.theme.ClubDeportivoAppTheme
import com.clubdeportivoapp.workers.DailyVencimientosWorker
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.clubdeportivoapp.data.session.SessionManager

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val startDest = intent.getStringExtra(DailyVencimientosWorker.EXTRA_DEST) ?: "home"

        setContent {
            ClubDeportivoAppTheme {
                AppNav(sessionManager = sessionManager, startDestination = startDest)
            }
        }
    }

    // Soporta abrir notificación con app ya en memoria
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val startDest = intent.getStringExtra(DailyVencimientosWorker.EXTRA_DEST) ?: "home"
        setContent {
            ClubDeportivoAppTheme {
                AppNav(sessionManager = sessionManager, startDestination = startDest)
            }
        }
    }
}
