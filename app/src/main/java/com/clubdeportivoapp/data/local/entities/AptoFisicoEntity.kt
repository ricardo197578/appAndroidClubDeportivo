/*
Para almacenar aptos físicos (fecha emisión/venc., médico, observaciones).
 Hoy la alta valida fechas, pero el apto puede persistirse acá.
 */

package com.clubdeportivoapp.data.local.entities
import androidx.room.*
import java.time.LocalDate

@Entity(
    tableName = "aptos_fisicos",
    foreignKeys = [ForeignKey(
        entity = SocioEntity::class, parentColumns = ["id"], childColumns = ["socioId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("socioId")]
)
data class AptoFisicoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val socioId: Long,
    val fechaEmision: LocalDate,
    val fechaVencimiento: LocalDate,
    val medico: String,
    val observaciones: String,
    val aprobado: Boolean = true
)
