package com.wexec.sempati.core.common.di

import com.wexec.sempati.core.common.api.AddPostApiService
import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.feature.main.addpost.AddPostRepository
import com.wexec.sempati.feature.main.addpost.AddPostRepositoryImpl
import com.wexec.sempati.feature.main.addpost.AddPostViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AddPostModule {

    @Provides
    @Singleton
    fun providesAddPostRepository(apiService: AddPostApiService): AddPostRepository {
        return AddPostRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun providesAddPostApiService(retrofit: Retrofit): AddPostApiService {
        return retrofit.create(AddPostApiService::class.java)
    }


}