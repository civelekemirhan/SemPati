package com.wexec.sempati.core.common.di

import com.google.gson.Gson
import com.wexec.sempati.core.common.api.ChatApiService
import com.wexec.sempati.core.common.api.ChatSocketDataSource
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.main.chat.ChatRepository
import com.wexec.sempati.feature.main.chat.ChatRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChatModule {


    @Provides
    @Singleton
    fun provideChatApiService(retrofit: Retrofit): ChatApiService {
        return retrofit.create(ChatApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideChatRepository(
        socketDataSource: ChatSocketDataSource,
        dataStoreManager: DataStoreManager,
        chatApiService: ChatApiService,
        gson: Gson
    ): ChatRepository {
        return ChatRepositoryImpl(socketDataSource, dataStoreManager, chatApiService, gson)
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }
}