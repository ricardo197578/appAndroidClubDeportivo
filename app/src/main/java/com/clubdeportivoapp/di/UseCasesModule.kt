/*
UseCasesModule.kt
Provee AltaSocioUseCase y PayCuotaUseCase listos para inyectar.

 */
package com.clubdeportivoapp.di

import com.clubdeportivoapp.data.local.dao.CuotaDao
import com.clubdeportivoapp.data.local.dao.SocioDao
import com.clubdeportivoapp.data.repository.AuthRepository
import com.clubdeportivoapp.data.repository.SocioRepository
import com.clubdeportivoapp.data.session.SessionManager
import com.clubdeportivoapp.domain.AltaSocioUseCase
import com.clubdeportivoapp.domain.PayCuotaUseCase
import com.clubdeportivoapp.domain.LoginUseCase
import com.clubdeportivoapp.domain.LogoutUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module @InstallIn(SingletonComponent::class)
object UseCasesModule {
    @Provides @Singleton fun provideAltaSocioUseCase(repo: SocioRepository) = AltaSocioUseCase(repo)
    @Provides @Singleton fun providePayCuotaUseCase(socioDao: SocioDao, cuotaDao: CuotaDao) =
        PayCuotaUseCase(socioDao, cuotaDao)

    @Provides fun provideLoginUseCase(
        repo: AuthRepository, session: SessionManager
    ) = LoginUseCase(repo, session)

    @Provides fun provideLogoutUseCase(session: SessionManager) = LogoutUseCase(session)

}
