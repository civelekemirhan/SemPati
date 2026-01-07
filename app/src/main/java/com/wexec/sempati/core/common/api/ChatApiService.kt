package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.ChatMessage
import com.wexec.sempati.core.common.model.ChatMessageDto
import com.wexec.sempati.core.common.model.ChatSummary
import com.wexec.sempati.core.common.model.PagedResponse
import com.wexec.sempati.core.common.model.SummaryUser
import com.wexec.sempati.core.common.util.ApiConstants
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ChatApiService {
    @GET(ApiConstants.Chat.HISTORY)
    suspend fun getChatHistory(@Path("otherUserId") recipientId: Int): ApiResponse<PagedResponse<ChatMessageDto>>

    @GET(ApiConstants.Chat.RECENT)
    suspend fun getRecentChats(): ApiResponse<List<ChatSummary>>

    @PATCH("/api/v1/chat/read/{otherUserId}")
    suspend fun markMessagesAsRead(@Path("otherUserId") otherUserId: Int): ApiResponse<String>

    @GET("/api/v1/chat/unread/count")
    suspend fun getUnreadCount(): ApiResponse<Long>

    @DELETE(ApiConstants.Chat.DELETE_MESSAGE)
    suspend fun deleteMessage(@Path("messageId") messageId: Long): ApiResponse<String>

    @Multipart
    @POST("/api/v1/chat/upload")
    suspend fun uploadMedia(
        @Part("recipientId") recipientId: RequestBody,
        @Part file: MultipartBody.Part,
        @Part("type") type: RequestBody
    ): ApiResponse<ChatMessageDto>

    @POST(ApiConstants.Chat.BLOCK_USER)
    suspend fun blockUser(@Path("userId") userId: Long): ApiResponse<String>

    @DELETE(ApiConstants.Chat.BLOCK_USER)
    suspend fun takeBackBlockedUser(@Path("userId") userId: Long): ApiResponse<String>

    @GET(ApiConstants.Chat.BLOCK_USER_LIST)
    suspend fun getBlockedUserList(): ApiResponse<List<SummaryUser>>

    @DELETE(ApiConstants.Chat.DELETE_CHAT_FROM_RECENT)
    suspend fun deleteFromChatRecent(@Path("chatId") chatId: String): ApiResponse<String>

}