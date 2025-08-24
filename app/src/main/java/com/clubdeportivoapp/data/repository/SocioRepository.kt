/*
SocioRepository.kt
Interface + SocioRepositoryImpl. Es la fachada entre dominio/UI y los DAOs.
Implementa: insertSocio, updateSocio, insertCuota, ultimaCuota,
sociosQueVencen(fecha), etc.
 */

package com.clubdeportivoapp.data.repository

import com.clubdeportivoapp.data.local.dao.CuotaDao
import com.clubdeportivoapp.data.local.dao.SocioDao
import com.clubdeportivoapp.data.local.entities.CuotaEntity
import com.clubdeportivoapp.data.local.entities.SocioEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

interface SocioRepository {
    fun observeSocios(): Flow<List<SocioEntity>>
    suspend fun getSocio(id: Long): SocioEntity?
    suspend fun insertSocio(socio: SocioEntity): Long
    suspend fun updateSocio(socio: SocioEntity)
    suspend fun insertCuota(cuota: CuotaEntity): Long
    suspend fun ultimaCuota(socioId: Long): CuotaEntity?
    suspend fun sociosQueVencen(fecha: LocalDate): List<SocioEntity>

    // ⬇️ NUEVO
    suspend fun deleteCuotaById(cuotaId: Long)
}

class SocioRepositoryImpl @Inject constructor(
    private val socioDao: SocioDao,
    private val cuotaDao: CuotaDao
) : SocioRepository {

    override fun observeSocios(): Flow<List<SocioEntity>> = socioDao.observeAll()
    override suspend fun getSocio(id: Long) = socioDao.byId(id)
    override suspend fun insertSocio(s: SocioEntity) = socioDao.insert(s)
    override suspend fun updateSocio(s: SocioEntity) = socioDao.update(s)
    override suspend fun insertCuota(c: CuotaEntity) = cuotaDao.insert(c)
    override suspend fun ultimaCuota(socioId: Long) = cuotaDao.ultimaCuota(socioId)
    override suspend fun sociosQueVencen(fecha: LocalDate) = socioDao.vencenEn(fecha)

    // ⬇️ NUEVO
    override suspend fun deleteCuotaById(cuotaId: Long) = cuotaDao.deleteById(cuotaId)
}



