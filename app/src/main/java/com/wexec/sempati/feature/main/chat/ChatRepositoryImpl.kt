package com.wexec.sempati.feature.main.chat

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.google.gson.Gson
import com.wexec.sempati.core.common.api.ChatApiService
import com.wexec.sempati.core.common.api.ChatSocketDataSource
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.*
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import ua.naiksoftware.stomp.dto.LifecycleEvent
import java.io.File
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val socketDataSource: ChatSocketDataSource,
    private val dataStoreManager: DataStoreManager,
    private val chatApiService: ChatApiService,
    private val gson: Gson
) : ChatRepository, CoreRepository() {

    private val TAG = "ChatRepository"

    override fun connect() {
        CoroutineScope(Dispatchers.IO).launch {
            val token = dataStoreManager.getAccessToken.first()
            socketDataSource.connect(token)
        }
    }

    override fun disconnect() {
        socketDataSource.disconnect()
    }

    override fun observeConnection(): Flow<LifecycleEvent.Type> = callbackFlow {
        val disposable = socketDataSource.observeLifecycle()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { event -> trySend(event.type) },
                { error -> Log.e(TAG, "Observer Hatası", error) }
            )
        awaitClose { disposable?.dispose() }
    }

    override fun sendMessage(content: String, recipientId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val myUserId = dataStoreManager.getUserId.first() ?: -1
            if (myUserId == -1) return@launch

            val request = SendMessageRequest(
                recipientId = recipientId,
                senderId = myUserId,
                content = content,
                type = "TEXT"
            )

            val jsonPayload = gson.toJson(request)
            socketDataSource.sendMessage("/app/chat", jsonPayload)
                ?.subscribeOn(Schedulers.io())
                ?.subscribe({}, { Log.e(TAG, "Mesaj gönderme hatası", it) })
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun observeMessages(): Flow<ChatMessage> = callbackFlow {
        val myUserId = dataStoreManager.getUserId.first() ?: -1
        val stream = socketDataSource.observeTopic("/user/queue/messages")

        val disposable = stream
            ?.subscribeOn(Schedulers.io())
            ?.observeOn(AndroidSchedulers.mainThread())
            ?.subscribe(
                { stompMessage ->
                    try {
                        val dto = gson.fromJson(stompMessage.payload, SocketMessageDto::class.java)
                        val domainMessage = dto.toDomain(myUserId)
                        trySend(domainMessage)
                    } catch (e: Exception) {
                        Log.e(TAG, "JSON Parse Hatası", e)
                    }
                },
                { error -> Log.e(TAG, "Mesaj dinleme hatası", error) }
            )
        awaitClose { disposable?.dispose() }
    }

    // --- API IMPLEMENTASYONLARI ---

    override suspend fun getChatHistory(recipientId: Int): BaseResponse<PagedResponse<ChatMessageDto>> {
        return safeApiCall { chatApiService.getChatHistory(recipientId) }
    }

    override suspend fun getRecentChats(): BaseResponse<List<ChatSummary>> {
        return safeApiCall { chatApiService.getRecentChats() }
    }

    override suspend fun markMessagesAsRead(recipientId: Int): BaseResponse<String> {
        return safeApiCall { chatApiService.markMessagesAsRead(recipientId) }
    }

    override suspend fun deleteMessage(messageId: Long): BaseResponse<String> {
        return safeApiCall { chatApiService.deleteMessage(messageId) }
    }

    override suspend fun getUnreadCount(): BaseResponse<Long> {
        return safeApiCall { chatApiService.getUnreadCount() }
    }

    override suspend fun uploadMedia(
        recipientId: Int,
        file: File,
        type: String
    ): BaseResponse<ChatMessageDto> {
        return safeApiCall {
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
            val recipientIdBody =
                recipientId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val typeBody = type.toRequestBody("text/plain".toMediaTypeOrNull())

            chatApiService.uploadMedia(recipientIdBody, body, typeBody)
        }
    }

    override suspend fun blockUser(userId: Long): BaseResponse<String> {
        return safeApiCall { chatApiService.blockUser(userId) }
    }

    override suspend fun takeBackBlockedUser(userId: Long): BaseResponse<String> {
        return safeApiCall { chatApiService.takeBackBlockedUser(userId) }
    }

    override suspend fun getBlockedUserList(): BaseResponse<List<SummaryUser>> {
        return safeApiCall { chatApiService.getBlockedUserList() }
    }

    override suspend fun deleteFromChatRecent(chatId: String): BaseResponse<String> {
        return safeApiCall { chatApiService.deleteFromChatRecent(chatId) }
    }
}