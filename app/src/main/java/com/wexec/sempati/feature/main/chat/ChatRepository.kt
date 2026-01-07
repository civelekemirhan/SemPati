package com.wexec.sempati.feature.main.chat

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.ChatMessage
import com.wexec.sempati.core.common.model.ChatMessageDto
import com.wexec.sempati.core.common.model.ChatSummary
import com.wexec.sempati.core.common.model.PagedResponse
import com.wexec.sempati.core.common.model.SummaryUser
import kotlinx.coroutines.flow.Flow
import ua.naiksoftware.stomp.dto.LifecycleEvent
import java.io.File

interface ChatRepository {
    // Socket İşlemleri
    fun connect()
    fun disconnect()
    fun observeConnection(): Flow<LifecycleEvent.Type>
    fun sendMessage(content: String, recipientId: Int)
    fun observeMessages(): Flow<ChatMessage>

    suspend fun getChatHistory(recipientId: Int): BaseResponse<PagedResponse<ChatMessageDto>>
    suspend fun getRecentChats(): BaseResponse<List<ChatSummary>>
    suspend fun markMessagesAsRead(recipientId: Int): BaseResponse<String>
    suspend fun deleteMessage(messageId: Long): BaseResponse<String>
    suspend fun getUnreadCount(): BaseResponse<Long>
    suspend fun uploadMedia(
        recipientId: Int,
        file: File,
        type: String
    ): BaseResponse<ChatMessageDto>

    suspend fun blockUser(userId: Long): BaseResponse<String>
    suspend fun takeBackBlockedUser(userId: Long): BaseResponse<String>
    suspend fun getBlockedUserList(): BaseResponse<List<SummaryUser>>
    suspend fun deleteFromChatRecent(chatId: String): BaseResponse<String>
}