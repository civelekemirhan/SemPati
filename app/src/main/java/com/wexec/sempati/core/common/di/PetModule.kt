package com.wexec.sempati.core.common.di

import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.api.PetService
import com.wexec.sempati.feature.main.addpet.PetRepository
import com.wexec.sempati.feature.main.addpet.PetRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PetModule {

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): PetService {
        return retrofit.create(PetService::class.java)
    }

    @Provides
    fun providePetRepository(petService: PetService): PetRepository {
        return PetRepositoryImpl(petService)
    }

}