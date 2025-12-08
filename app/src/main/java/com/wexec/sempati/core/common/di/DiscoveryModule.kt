package com.wexec.sempati.di // Veya feature paketinin altında olabilir

import com.wexec.sempati.core.common.api.DiscoveryApiService
import com.wexec.sempati.feature.main.discovery.DiscoveryRepository
import com.wexec.sempati.feature.main.discovery.DiscoveryRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DiscoveryModule {

    @Provides
    @Singleton
    fun provideDiscoveryApiService(retrofit: Retrofit): DiscoveryApiService {
        return retrofit.create(DiscoveryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDiscoveryRepository(apiService: DiscoveryApiService): DiscoveryRepository {
        return DiscoveryRepositoryImpl(apiService)
    }
}