package com.wexec.sempati.core.common.di

import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.feature.auth.repository.AuthRepositoryImpl
import com.wexec.sempati.feature.auth.repository.AuthRepository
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
    fun provideLoginApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideLoginRepository(
        loginApiService: AuthApiService
    ): AuthRepository {
        return AuthRepositoryImpl(loginApiService)
    }
}
