package com.simats.focus_shield.di

import com.simats.focus_shield.data.repository.AnalyticsRepositoryImpl
import com.simats.focus_shield.data.repository.AuthRepositoryImpl
import com.simats.focus_shield.data.repository.SessionRepositoryImpl
import com.simats.focus_shield.domain.repository.AnalyticsRepository
import com.simats.focus_shield.domain.repository.AuthRepository
import com.simats.focus_shield.domain.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(
        sessionRepositoryImpl: SessionRepositoryImpl
    ): SessionRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(
        analyticsRepositoryImpl: AnalyticsRepositoryImpl
    ): AnalyticsRepository
}
