package com.wexec.sempati.feature.main.chat.chatdetail

import ChatIntent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.ChatMessage
import com.wexec.sempati.core.common.model.toDomain
import com.wexec.sempati.feature.main.chat.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ua.naiksoftware.stomp.dto.LifecycleEvent
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<ChatUiDataState, ChatIntent>(ChatUiDataState()) {

    private var messageCollectionJob: Job? = null

    init {
        // Socket bağlantısını biz başlatmıyoruz (GlobalVM yapıyor).
        // Biz sadece mesajları ve bağlantı durumunu dinliyoruz.
        startCollectingMessages()
        observeConnectionStatus()
    }

    private fun observeConnectionStatus() {
        viewModelScope.launch {
            repository.observeConnection().collect { type ->
                // UI'da yeşil/kırmızı nokta göstermek istersen bu state'i kullanabilirsin
                if (type == LifecycleEvent.Type.OPENED) {
                    updateState { copy(isConnected = true) }
                } else if (type == LifecycleEvent.Type.ERROR || type == LifecycleEvent.Type.CLOSED) {
                    updateState { copy(isConnected = false) }
                }
            }
        }
    }

    private fun startCollectingMessages() {
        if (messageCollectionJob?.isActive == true) return

        messageCollectionJob = viewModelScope.launch {
            repository.observeMessages().collect { newMessage ->
                val currentOpenChatId = uiDataState.value.recipientId

                // Mesaj bu sohbet penceresine mi ait?
                val belongsToThisChat = if (newMessage.isFromMe) {
                    newMessage.recipientId == currentOpenChatId
                } else {
                    newMessage.senderId == currentOpenChatId
                }

                if (belongsToThisChat) {
                    updateState { copy(messages = messages + newMessage) }
                    // Karşıdan geldiyse ve bu ekran açıksa okundu olarak işaretle
                    if (!newMessage.isFromMe) {
                        markAsRead(currentOpenChatId)
                    }
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun handleIntent(intent: ChatIntent) {
        when (intent) {
            // Bu intentler artık sadece durumu kontrol etmek için var, bağlantıyı kesmek için değil
            ChatIntent.InitializeSocket -> {
                if (!uiDataState.value.isConnected) repository.connect() // Sadece kopuksa dene
            }

            ChatIntent.DisconnectSocket -> {
                // Ekrandan çıkarken disconnect yapmıyoruz. Sadece job iptal edilebilir.
                messageCollectionJob?.cancel()
            }

            is ChatIntent.SetRecipient -> {
                updateState { copy(recipientId = intent.recipientId) }
                loadChatHistory(intent.recipientId)
                markAsRead(intent.recipientId)
            }

            is ChatIntent.SendMessage -> sendMessage(intent.content)
            is ChatIntent.InputChanged -> updateState { copy(messageInput = intent.text) }
            is ChatIntent.SendImage -> sendImage(intent.file)
            is ChatIntent.DeleteMessage -> deleteMessage(intent.messageId)
            is ChatIntent.SendAudio -> sendAudio(intent.file)
            ChatIntent.BlockUser -> blockUser()
        }
    }

    private fun blockUser() {
        val recipientId = uiDataState.value.recipientId
        if (recipientId == -1) return

        viewModelScope.launch {
            val response = repository.blockUser(recipientId.toLong())
            if (response is BaseResponse.Success) {
                Log.d("ChatViewModel", "Kullanıcı engellendi.")
            } else if (response is BaseResponse.Error) {
                errorHandling(response.error)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun sendMessage(content: String) {
        val currentRecipientId = uiDataState.value.recipientId
        if (currentRecipientId != -1 && content.isNotBlank()) {
            val now = LocalDateTime.now()
            // Geçici mesajı ekrana bas (Optimistic UI)
            val tempMessage = ChatMessage(
                id = System.currentTimeMillis(),
                content = content,
                isFromMe = true,
                recipientId = currentRecipientId,
                rawDate = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")),
                timeFormatted = now.format(
                    DateTimeFormatter.ofPattern(
                        "HH:mm",
                        Locale.getDefault()
                    )
                )
            )
            updateState { copy(messages = messages + tempMessage, messageInput = "") }
            repository.sendMessage(content, currentRecipientId)
        }
    }

    private fun markAsRead(recipientId: Int) {
        viewModelScope.launch { repository.markMessagesAsRead(recipientId) }
    }

    private fun deleteMessage(messageId: Long) {
        viewModelScope.launch {
            val updatedList = uiDataState.value.messages.filter { it.id != messageId }
            updateState { copy(messages = updatedList) }
            repository.deleteMessage(messageId)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun sendImage(file: File) {
        val recipientId = uiDataState.value.recipientId
        if (recipientId == -1) return

        viewModelScope.launch {
            val response = repository.uploadMedia(recipientId, file, "IMAGE")
            handleMediaResponse(response)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun sendAudio(file: File) {
        val recipientId = uiDataState.value.recipientId
        if (recipientId == -1) return

        viewModelScope.launch {
            val response = repository.uploadMedia(recipientId, file, "AUDIO")
            handleMediaResponse(response)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun handleMediaResponse(response: BaseResponse<com.wexec.sempati.core.common.model.ChatMessageDto>) {
        if (response is BaseResponse.Success) {
            viewModelScope.launch {
                val myUserId = dataStoreManager.getUserId.first() ?: 0
                val newMessage = response.data.toDomain(myUserId)
                updateState { copy(messages = messages + newMessage) }
            }
        } else if (response is BaseResponse.Error) {
            errorHandling(response.error)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadChatHistory(recipientId: Int) {
        viewModelScope.launch {
            val myUserId = dataStoreManager.getUserId.first() ?: 0
            val history = repository.getChatHistory(recipientId)
            if (history is BaseResponse.Success) {
                val domainList = history.data.content?.map { it.toDomain(myUserId) } ?: emptyList()
                updateState { copy(messages = domainList.reversed()) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // DİKKAT: Sadece mesajları dinlemeyi bırak, socket'i koparma!
        messageCollectionJob?.cancel()
    }
}