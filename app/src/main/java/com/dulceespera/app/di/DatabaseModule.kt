package com.dulceespera.app.di

import android.content.Context
import com.dulceespera.app.BuildConfig
import com.dulceespera.app.data.local.dao.AuditoriaDao
import com.dulceespera.app.data.local.dao.GestanteDao
import com.dulceespera.app.data.local.dao.UsuarioDao
import com.dulceespera.app.data.local.database.AppDatabase
import com.dulceespera.app.security.GestorSesion
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /** Una sola instancia de la base cifrada para toda la aplicación. */
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getInstance(context)

    @Provides
    fun provideGestanteDao(db: AppDatabase): GestanteDao = db.gestanteDao()

    @Provides
    fun provideUsuarioDao(db: AppDatabase): UsuarioDao = db.usuarioDao()

    @Provides
    fun provideAuditoriaDao(db: AppDatabase): AuditoriaDao = db.auditoriaDao()

    @Provides
    @Singleton
    fun provideGestorSesion(): GestorSesion =
        GestorSesion(inactividadMaximaMs = BuildConfig.INACTIVIDAD_MINUTOS * 60_000L)
}
