/*
 * DatabaseModule.kt
 * Provee AppDatabase y sus DAOs como @Singleton con Hilt.
 */
package com.clubdeportivoapp.di

import android.content.Context
import androidx.room.Room
import com.clubdeportivoapp.data.local.AppDatabase
import com.clubdeportivoapp.data.local.dao.CuotaDao
import com.clubdeportivoapp.data.local.dao.SocioDao
import com.clubdeportivoapp.data.local.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "club.db")
            .fallbackToDestructiveMigration() // en dev está bien; en prod usar migraciones
            .build()

    @Provides
    fun provideSocioDao(db: AppDatabase): SocioDao = db.socioDao()

    @Provides
    fun provideCuotaDao(db: AppDatabase): CuotaDao = db.cuotaDao()

    @Provides fun provideUsuarioDao(db: AppDatabase): UsuarioDao = db.usuarioDao()

}
