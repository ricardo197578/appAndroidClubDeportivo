package com.clubdeportivoapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.clubdeportivoapp.data.local.entities.UsuarioEntity



@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuario WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): UsuarioEntity?
}

