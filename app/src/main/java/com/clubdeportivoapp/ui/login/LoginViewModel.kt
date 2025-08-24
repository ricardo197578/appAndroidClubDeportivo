package com.clubdeportivoapp.ui.login

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clubdeportivoapp.data.local.entities.UsuarioEntity
import com.clubdeportivoapp.domain.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    // ✅ campos de entrada
    val user = mutableStateOf("")
    val pass = mutableStateOf("")
    val loading = mutableStateOf(false)
    val error = mutableStateOf<String?>(null)

    // ✅ usuario logueado (flujo que observa LoginScreen)
    private val _usuarioLogueado = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioLogueado: StateFlow<UsuarioEntity?> = _usuarioLogueado

    fun doLogin() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                val usuario = loginUseCase(user.value, pass.value)
                if (usuario != null) {
                    _usuarioLogueado.value = usuario   // 🔹 guardamos el user logueado
                } else {
                    error.value = "Usuario o contraseña incorrectos"
                }
            } catch (e: Exception) {
                error.value = "Error: ${e.message}"
            } finally {
                loading.value = false
            }
        }
    }
}


