/*
PayCuotaUseCase.kt
Registra pago de una cuota: crea CuotaEntity con hoy y calcula nextVto = hoy + 1 mes, después actualiza Socio.fechaVencimientoCuota = nextVto. Devuelve datos para poder deshacer.
 */
package com.clubdeportivoapp.domain

import com.clubdeportivoapp.data.local.MetodoPago
import com.clubdeportivoapp.data.local.dao.CuotaDao
import com.clubdeportivoapp.data.local.dao.SocioDao
import com.clubdeportivoapp.data.local.entities.CuotaEntity
import java.time.LocalDate
import javax.inject.Inject

class PayCuotaUseCase @Inject constructor(
    private val socioDao: SocioDao,
    private val cuotaDao: CuotaDao
) {
    /**
     * Inserta cuota pagada, avanza vencimiento y devuelve el ID de la cuota creada.
     */
    suspend operator fun invoke(
        socioId: Long,
        monto: Double,
        metodo: MetodoPago
    ): Long {
        val hoy = LocalDate.now()
        val socio = socioDao.byId(socioId) ?: error("Socio inexistente")
        val currentVto = socio.fechaVencimientoCuota ?: hoy
        val nextVto = currentVto.plusMonths(1)

        val cuotaId = cuotaDao.insert(
            CuotaEntity(
                socioId = socioId,
                monto = monto,
                fechaPago = hoy,
                fechaVencimiento = nextVto,
                metodoPago = metodo,
                cuotas = 1,
                pagada = true
            )
        )
        socioDao.update(socio.copy(fechaVencimientoCuota = nextVto))
        return cuotaId
    }
}


/*package com.clubdeportivoapp.domain

import com.clubdeportivoapp.data.local.MetodoPago
import com.clubdeportivoapp.data.local.dao.CuotaDao
import com.clubdeportivoapp.data.local.dao.SocioDao
import com.clubdeportivoapp.data.local.entities.CuotaEntity
import java.time.LocalDate

class PayCuotaUseCase(
    private val socioDao: SocioDao,
    private val cuotaDao: CuotaDao
) {
    suspend operator fun invoke(
        socioId: Long,
        monto: Double,
        metodo: MetodoPago
    ) {
        val hoy = LocalDate.now()

        val ultima = cuotaDao.ultimaCuota(socioId)
        val nextVto = (ultima?.fechaVencimiento ?: hoy).plusMonths(1)

        // ✅ parámetros NOMBRADOS (evita desorden)
        cuotaDao.insert(
            CuotaEntity(
                socioId = socioId,
                monto = monto,
                fechaPago = hoy,
                fechaVencimiento = nextVto,
                metodoPago = metodo,
                cuotas = 1,
                pagada = true
            )
        )

        val socio = socioDao.byId(socioId) ?: error("Socio inexistente")
        socioDao.update(socio.copy(fechaVencimientoCuota = nextVto))
    }
}

*/