package com.nattwoo.alertavecinal.di

import com.nattwoo.alertavecinal.data.local.prefs.PreferencesRepositoryImpl
import com.nattwoo.alertavecinal.data.repository.AuthRepositoryImpl
import com.nattwoo.alertavecinal.data.repository.IncidentRepositoryImpl
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Vincula cada contrato del dominio con su implementación en la capa data. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindIncidentRepository(impl: IncidentRepositoryImpl): IncidentRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
