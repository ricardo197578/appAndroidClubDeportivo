/*
@Entity(tableName = "cuota"). Cada pago registrado: socioId (FK),
 monto, fechaPago, fechaVencimiento, metodoPago, cuotas, pagada.
 */

package com.clubdeportivoapp.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.clubdeportivoapp.data.local.MetodoPago
import java.time.LocalDate

@Entity(
    tableName = "cuota",
    indices = [Index(value = ["socioId"])]
)
data class CuotaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val socioId: Long,
    val monto: Double,
    val fechaPago: LocalDate,
    val fechaVencimiento: LocalDate,
    val metodoPago: MetodoPago,
    val cuotas: Int,
    val pagada: Boolean
)
