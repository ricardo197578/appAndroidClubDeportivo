/*
DAO de socios: insert, update, byId, observeAll() (Flow para listas),
y consulta para vencimientos (socios con fechaVencimientoCuota == fecha
 o criterio similar).
 */
package com.clubdeportivoapp.data.local.dao
import androidx.room.*
import com.clubdeportivoapp.data.local.entities.SocioEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface SocioDao {
    @Insert suspend fun insert(socio: SocioEntity): Long
    @Update suspend fun update(socio: SocioEntity)
    @Query("SELECT * FROM socios WHERE id=:id") suspend fun byId(id: Long): SocioEntity?
    @Query("SELECT * FROM socios ORDER BY apellido, nombre") fun observeAll(): Flow<List<SocioEntity>>
    @Query("SELECT * FROM socios WHERE fechaVencimientoCuota = :hoy") suspend fun vencenEn(hoy: LocalDate): List<SocioEntity>
}
