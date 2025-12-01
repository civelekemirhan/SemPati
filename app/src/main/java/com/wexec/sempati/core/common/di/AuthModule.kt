package com.wexec.sempati.core.common.di

import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.auth.repository.AuthRepository
import com.wexec.sempati.feature.auth.repository.AuthRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        authApiService: AuthApiService,
        dataStoreManager: DataStoreManager
    ): AuthRepository {
        return AuthRepositoryImpl(authApiService, dataStoreManager)
    }
}