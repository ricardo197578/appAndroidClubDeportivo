package com.clubdeportivoapp.ui.login

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import com.clubdeportivoapp.data.local.entities.UsuarioEntity

@HiltViewModel
class SessionViewModel @Inject constructor() : ViewModel() {

    // Usuario actualmente logueado (null si no hay sesión activa)
    private val _user = MutableStateFlow<UsuarioEntity?>(null)
    val user: StateFlow<UsuarioEntity?> = _user

    fun setSession(usuario: UsuarioEntity) {
        _user.value = usuario
    }

    fun clearSession() {
        _user.value = null
    }

    fun setSession(usuario: Any?) {

    }
}
