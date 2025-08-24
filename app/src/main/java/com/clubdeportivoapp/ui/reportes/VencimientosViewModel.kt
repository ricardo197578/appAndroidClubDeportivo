/*
VencimientosViewModel.kt
Carga la fecha (hoy), consulta repo.sociosQueVencen(fecha).
registrarPago(socio) → llama PayCuotaUseCase + refresca lista.
Mantiene ultimoPago y deshacerPago() para el Snackbar con “Deshacer”.
 */

package com.clubdeportivoapp.ui.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clubdeportivoapp.data.local.MetodoPago
import com.clubdeportivoapp.data.local.entities.SocioEntity
import com.clubdeportivoapp.data.repository.SocioRepository
import com.clubdeportivoapp.domain.PayCuotaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class VencimientosViewModel @Inject constructor(
    private val repo: SocioRepository,
    private val pay: PayCuotaUseCase
) : ViewModel() {

    private val _fecha = MutableStateFlow(LocalDate.now())
    val fecha = _fecha.asStateFlow()

    private val _socios = MutableStateFlow<List<SocioEntity>>(emptyList())
    val socios = _socios.asStateFlow()

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg = _errorMsg.asStateFlow()

    // Estado del último pago (para "Deshacer")
    data class UltimoPago(val socioId: Long, val cuotaId: Long, val fechaVtoAnterior: LocalDate?)
    private val _ultimoPago = MutableStateFlow<UltimoPago?>(null)
    val ultimoPago = _ultimoPago.asStateFlow()

    fun cargar(fecha: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            _fecha.value = fecha
            _socios.value = repo.sociosQueVencen(fecha)
        }
    }

    fun registrarPago(
        socio: SocioEntity,
        monto: Double,
        metodo: MetodoPago
    ) {
        viewModelScope.launch {
            _errorMsg.value = null
            runCatching {
                // Guardamos el vencimiento previo para poder revertir
                val prevVto = repo.getSocio(socio.id)?.fechaVencimientoCuota
                val cuotaId = pay(socio.id, monto, metodo)
                _ultimoPago.value = UltimoPago(socio.id, cuotaId, prevVto)
            }.onSuccess {
                _socios.value = repo.sociosQueVencen(_fecha.value) // refresca
            }.onFailure { e ->
                _errorMsg.value = e.message ?: "Error al registrar el pago"
            }
        }
    }

    fun deshacerPago() {
        viewModelScope.launch {
            val last = _ultimoPago.value ?: return@launch
            runCatching {
                // Borramos la cuota y restauramos el vencimiento anterior
                repo.deleteCuotaById(last.cuotaId)
                repo.getSocio(last.socioId)?.let { s ->
                    repo.updateSocio(s.copy(fechaVencimientoCuota = last.fechaVtoAnterior))
                }
            }.onSuccess {
                _ultimoPago.value = null
                _socios.value = repo.sociosQueVencen(_fecha.value) // refresca
            }.onFailure { e ->
                _errorMsg.value = e.message ?: "No se pudo deshacer"
            }
        }
    }
}


/*package com.clubdeportivoapp.ui.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clubdeportivoapp.data.local.MetodoPago
import com.clubdeportivoapp.data.local.entities.SocioEntity
import com.clubdeportivoapp.data.repository.SocioRepository
import com.clubdeportivoapp.domain.PayCuotaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class VencimientosViewModel @Inject constructor(
    private val repo: SocioRepository,
    private val pay: PayCuotaUseCase
) : ViewModel() {

    private val _fecha = MutableStateFlow(LocalDate.now())
    val fecha = _fecha.asStateFlow()

    private val _socios = MutableStateFlow<List<SocioEntity>>(emptyList())
    val socios = _socios.asStateFlow()

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg = _errorMsg.asStateFlow()

    fun cargar(fecha: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            _fecha.value = fecha
            _socios.value = repo.sociosQueVencen(fecha)
        }
    }

    /**
     * Registra el pago de una cuota para el socio dado, avanza el vencimiento
     * y refresca la lista de socios que vencen en la fecha seleccionada.
     */
    fun registrarPago(
        socio: SocioEntity,
        monto: Double = 10000.0,                      // valor por defecto; podés pasarlo desde la UI
        metodo: MetodoPago = MetodoPago.EFECTIVO
    ) {
        viewModelScope.launch {
            _errorMsg.value = null
            runCatching {
                pay(socio.id, monto, metodo)         // Use case: inserta cuota pagada y actualiza vencimiento
            }.onSuccess {
                // Recargar con la fecha actualmente seleccionada (no necesariamente "hoy")
                _socios.value = repo.sociosQueVencen(_fecha.value)
            }.onFailure { e ->
                _errorMsg.value = e.message ?: "Error al registrar el pago"
            }
        }
    }
}
*/
