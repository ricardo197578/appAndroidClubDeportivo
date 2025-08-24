package com.clubdeportivoapp.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(
    tableName = "usuario",
    indices = [Index(value = ["username"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val role: Rol,
    val salt: String,
    val passwordHash: String
)

enum class Rol { ADMIN, SOCIO, NO_SOCIO, PROFESOR }

class Converters {
    @TypeConverter
    fun fromRol(value: Rol): String = value.name

    @TypeConverter
    fun toRol(value: String): Rol = Rol.valueOf(value)
}