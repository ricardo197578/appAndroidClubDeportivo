/*
@Entity(tableName = "socio"). Representa al socio: id, persona,
nroSocio, fechaInscripcion, estadoActivo, fechaVencimientoCuota.
 */
package com.clubdeportivoapp.data.local.entities
import androidx.room.*
import java.time.LocalDate

@Entity(tableName = "socios")
data class SocioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @Embedded val persona: PersonaEmbeddable,
    val nroSocio: Int,
    val fechaInscripcion: LocalDate,
    val estadoActivo: Boolean,
    val fechaVencimientoCuota: LocalDate?
)
