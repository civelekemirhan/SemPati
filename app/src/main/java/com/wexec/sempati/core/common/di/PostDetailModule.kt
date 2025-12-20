package com.wexec.sempati.core.common.di

import com.wexec.sempati.core.common.api.PetService
import com.wexec.sempati.core.common.api.PostDetailApiService
import com.wexec.sempati.feature.main.postdetail.PostDetailRepository
import com.wexec.sempati.feature.main.postdetail.PostDetailRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class PostDetailModule {


    @Provides
    @Singleton
    fun providesPostDetailApiService(retrofit: Retrofit): PostDetailApiService{
        return retrofit.create(PostDetailApiService::class.java)
    }

    @Provides
    @Singleton
    fun providesPostDetailRepository(postDetailApiService: PostDetailApiService): PostDetailRepository{
        return PostDetailRepositoryImpl(postDetailApiService)
    }

}