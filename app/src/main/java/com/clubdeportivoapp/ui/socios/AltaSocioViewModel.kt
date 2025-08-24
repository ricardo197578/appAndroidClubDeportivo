/*
AltaSocioViewModel.kt
Estado del formulario con mutableStateOf(...). Llama a AltaSocioUseCase, expone creando, errorMsg y socioIdCreado.
 */

package com.clubdeportivoapp.ui.socios

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clubdeportivoapp.data.local.entities.PersonaEmbeddable
import com.clubdeportivoapp.domain.AltaSocioParams
import com.clubdeportivoapp.domain.AltaSocioUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AltaSocioViewModel @Inject constructor(
    private val altaSocio: AltaSocioUseCase
) : ViewModel() {

    // Campos de formulario (texto para simplificar)
    var nombre = mutableStateOf("")
    var apellido = mutableStateOf("")
    var dni = mutableStateOf("")
    var direccion = mutableStateOf("")
    var telefono = mutableStateOf("")
    var email = mutableStateOf("")

    var fechaNacText = mutableStateOf("1990-01-01")
    var aptoEmisionText = mutableStateOf(LocalDate.now().toString())
    var aptoVencText = mutableStateOf(LocalDate.now().plusMonths(12).toString())
    var medico = mutableStateOf("")
    var observaciones = mutableStateOf("")
    var montoCuotaText = mutableStateOf("10000")

    // Estado de resultado
    var creando = mutableStateOf(false)
    var errorMsg = mutableStateOf<String?>(null)
    var socioIdCreado = mutableStateOf<Long?>(null)

    fun crearSocio() = viewModelScope.launch {
        creando.value = true
        errorMsg.value = null
        socioIdCreado.value = null

        runCatching {
            val nacimiento = parseDate(fechaNacText.value)
            val aptoEmision = parseDate(aptoEmisionText.value)
            val aptoVenc = parseDate(aptoVencText.value)

            val persona = PersonaEmbeddable(
                nombre = nombre.value.trim(),
                apellido = apellido.value.trim(),
                dni = dni.value.trim(),
                fechaNacimientoEpoch = nacimiento.toEpochDay(),
                direccion = direccion.value.trim(),
                telefono = telefono.value.trim(),
                email = email.value.trim()
            )

            altaSocio(
                AltaSocioParams(
                    persona = persona,
                    fechaInscripcion = LocalDate.now(),
                    aptoEmision = aptoEmision,
                    aptoVencimiento = aptoVenc,
                    medico = medico.value.trim(),
                    observaciones = observaciones.value.ifBlank { null },
                    montoCuotaInicial = montoCuotaText.value.toDouble()
                )
            )
        }.onSuccess { id ->
            socioIdCreado.value = id
        }.onFailure { e ->
            errorMsg.value = e.message ?: "Error desconocido"
        }

        creando.value = false
    }

    private fun parseDate(text: String): LocalDate =
        runCatching { LocalDate.parse(text) }
            .getOrElse { throw IllegalArgumentException("Fecha inválida: $text. Formato esperado: YYYY-MM-DD") }
}
