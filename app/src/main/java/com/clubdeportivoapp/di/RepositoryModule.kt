// app/src/main/java/com/clubdeportivoapp/di/RepositoryModule.kt
package com.clubdeportivoapp.di

import com.clubdeportivoapp.data.local.dao.CuotaDao
import com.clubdeportivoapp.data.local.dao.SocioDao
import com.clubdeportivoapp.data.repository.SocioRepository
import com.clubdeportivoapp.data.repository.SocioRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSocioRepository(
        socioDao: SocioDao,
        cuotaDao: CuotaDao
    ): SocioRepository = SocioRepositoryImpl(socioDao, cuotaDao)
}
