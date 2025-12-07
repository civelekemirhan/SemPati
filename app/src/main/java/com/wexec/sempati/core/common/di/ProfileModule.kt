package com.wexec.sempati.core.common.di

import com.wexec.sempati.core.common.api.ProfileApiService
import com.wexec.sempati.feature.main.profile.ProfileRepository
import com.wexec.sempati.feature.main.profile.ProfileRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {


    @Provides
    @Singleton
    fun providesProfileRepository(apiService: ProfileApiService): ProfileRepository {
        return ProfileRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun providesProfileApiService(retrofit: Retrofit): ProfileApiService {
        return retrofit.create(ProfileApiService::class.java)
    }


}