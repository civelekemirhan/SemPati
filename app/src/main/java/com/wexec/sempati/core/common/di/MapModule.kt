package com.wexec.sempati.core.common.di

import android.location.Geocoder
import com.wexec.sempati.core.common.api.MapApiService
import com.wexec.sempati.core.common.api.PetService
import com.wexec.sempati.feature.main.addpet.PetRepository
import com.wexec.sempati.feature.main.addpet.PetRepositoryImpl
import com.wexec.sempati.feature.main.map.MapRepository
import com.wexec.sempati.feature.main.map.MapRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MapModule {

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): MapApiService {
        return retrofit.create(MapApiService::class.java)
    }

    @Provides
    fun providePetRepository(mapApiService: MapApiService, geocoder: Geocoder): MapRepository {
        return MapRepositoryImpl(mapApiService, geocoder)
    }

}