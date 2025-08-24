/*
@TypeConverter para LocalDate y para el enum MetodoPago,
para que Room sepa guardarlos en SQLite.
 */
package com.clubdeportivoapp.data.local

import androidx.room.TypeConverter //tambien lo usa login
import java.time.LocalDate
//para login
import com.clubdeportivoapp.data.local.entities.Rol


enum class MetodoPago { EFECTIVO, TARJETA_CREDITO }

class Converters {
    @TypeConverter fun fromEpoch(v: Long?): LocalDate? = v?.let(LocalDate::ofEpochDay)
    @TypeConverter fun toEpoch(d: LocalDate?): Long? = d?.toEpochDay()
    @TypeConverter fun fromMetodoPago(v: String?): MetodoPago? = v?.let(MetodoPago::valueOf)
    @TypeConverter fun toMetodoPago(m: MetodoPago?): String? = m?.name
    @TypeConverter fun fromRol(r: Rol?): String? = r?.name     //para login
    @TypeConverter fun toRol(s: String?): Rol? = s?.let { Rol.valueOf(it) } //para login
}


