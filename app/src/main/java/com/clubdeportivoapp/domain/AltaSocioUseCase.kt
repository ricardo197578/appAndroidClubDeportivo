/*
AltaSocioUseCase.kt
Reglas de alta: valida apto vigente y monto > 0, genera nroSocio si no viene, inserta Socio, crea primer Cuota y actualiza fechaVencimientoCuota al próximo mes.
 */
package com.clubdeportivoapp.domain

import com.clubdeportivoapp.data.local.MetodoPago
import com.clubdeportivoapp.data.local.entities.CuotaEntity
import com.clubdeportivoapp.data.local.entities.PersonaEmbeddable
import com.clubdeportivoapp.data.local.entities.SocioEntity
import com.clubdeportivoapp.data.repository.SocioRepository
import java.time.LocalDate
import kotlin.math.abs

data class AltaSocioParams(
    val persona: PersonaEmbeddable,
    val nroSocio: Int? = null,
    val fechaInscripcion: LocalDate,
    val aptoEmision: LocalDate,
    val aptoVencimiento: LocalDate,
    val medico: String,
    val observaciones: String?,
    val montoCuotaInicial: Double,
    val generarCarnet: Boolean = true
)

class AltaSocioUseCase(private val repo: SocioRepository) {
    suspend operator fun invoke(p: AltaSocioParams): Long {
        val hoy = LocalDate.now()
        require(p.aptoVencimiento >= hoy) { "El Apto Físico debe estar vigente" }
        require(p.montoCuotaInicial > 0.0) { "Monto de cuota inválido" }

        val nro = p.nroSocio ?: abs(p.persona.dni.hashCode())

        // 👇 PARÁMETROS NOMBRADOS (saltamos el id que tiene default = 0)
        val socioId = repo.insertSocio(
            SocioEntity(
                persona = p.persona,
                nroSocio = nro,
                fechaInscripcion = p.fechaInscripcion,
                estadoActivo = true,
                fechaVencimientoCuota = null
            )
        )

        val proximoMes = hoy.plusMonths(1)
        //este vale solo lo modifico para probar
        //val primerVto = proximoMes.withDayOfMonth(minOf(hoy.dayOfMonth, proximoMes.lengthOfMonth()))

        val primerVto = LocalDate.now() // SOLO para probar

        // 👇 También nombrados aquí (CuotaEntity tiene id primero con default)
        repo.insertCuota(
            CuotaEntity(
                socioId = socioId,
                monto = p.montoCuotaInicial,
                fechaPago = hoy,
                fechaVencimiento = primerVto,
                metodoPago = MetodoPago.EFECTIVO,
                cuotas = 1,
                pagada = true
            )
        )

        val socio = repo.getSocio(socioId) ?: error("Socio no encontrado")
        repo.updateSocio(socio.copy(fechaVencimientoCuota = primerVto))
        return socioId
    }
}
