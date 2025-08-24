/*
@Database(entities = [...]) + versión. Expone abstract fun socioDao()
y cuotaDao().
 */
package com.clubdeportivoapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.clubdeportivoapp.data.local.dao.CuotaDao
import com.clubdeportivoapp.data.local.dao.SocioDao
import com.clubdeportivoapp.data.local.dao.UsuarioDao
import com.clubdeportivoapp.data.local.entities.CuotaEntity
import com.clubdeportivoapp.data.local.entities.SocioEntity
import com.clubdeportivoapp.data.local.entities.UsuarioEntity

@Database(
    entities = [
        SocioEntity::class,
        CuotaEntity::class,
        UsuarioEntity::class
    ],
    version = 1,
    exportSchema = true // si tenés ksp { arg("room.schemaLocation", "...") }
)
@TypeConverters(Converters::class) // si tenés un Converters.kt en este mismo paquete
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun socioDao(): SocioDao
    abstract fun cuotaDao(): CuotaDao
}
