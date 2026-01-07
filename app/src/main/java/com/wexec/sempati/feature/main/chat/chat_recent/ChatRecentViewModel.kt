package com.wexec.sempati.feature.main.chat.chat_recent

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.ChatMessage
import com.wexec.sempati.core.common.model.ChatSummary
import com.wexec.sempati.feature.main.chat.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatRecentViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<ChatRecentUiDataState, ChatRecentIntent>(ChatRecentUiDataState()) {

    private var messageCollectionJob: Job? = null
    private var myUserId: Int = -1

    init {
        initializeData()
    }

    private fun initializeData() {
        viewModelScope.launch {
            // 1. Kendi ID'mizi alalım
            val id = dataStoreManager.getUserId.firstOrNull()
            if (id != null) {
                myUserId = id
                Log.d("ChatRecentVM", "My User ID: $myUserId")
            }

            // 2. API'den mevcut listeyi çekelim
            getChatRecent()

            // 3. Socket üzerinden gelen canlı mesajları dinlemeye başlayalım
            // (NOT: Bağlantıyı MainScreen/GlobalViewModel kuruyor)
            startCollectingMessages()
        }
    }

    override suspend fun handleIntent(intent: ChatRecentIntent) {
        when (intent) {
            ChatRecentIntent.Refresh -> getChatRecent()
            is ChatRecentIntent.DeleteChat -> deleteChat(intent.chatId)

            is ChatRecentIntent.SearchQueryChanged -> filterChats(intent.query)
            is ChatRecentIntent.ToggleSearch -> {
                updateState {
                    copy(
                        isSearchActive = intent.isActive,
                        searchQuery = if (!intent.isActive) "" else searchQuery,
                        chatRecentList = if (!intent.isActive) allChats else chatRecentList
                    )
                }
            }

            // Engellenenler Yönetimi
            ChatRecentIntent.ShowBlockedUsers -> {
                updateState { copy(isBlockedDialogVisible = true) }
                fetchBlockedUsers()
            }

            ChatRecentIntent.HideBlockedUsers -> updateState { copy(isBlockedDialogVisible = false) }
            is ChatRecentIntent.UnblockUser -> unblockUser(intent.userId)
        }
    }

    private fun getChatRecent() {
        viewModelScope.launch {
            val response = repository.getRecentChats()
            if (response is BaseResponse.Success) {
                updateState {
                    copy(
                        allChats = response.data,
                        chatRecentList = response.data
                    )
                }
            } else if (response is BaseResponse.Error) {
                errorHandling(response.error)
            }
        }
    }

    private fun startCollectingMessages() {
        // Eğer zaten dinliyorsak tekrar başlatma
        if (messageCollectionJob?.isActive == true) return

        messageCollectionJob = viewModelScope.launch {
            Log.d("ChatRecentVM", "🎧 Canlı mesajlar dinleniyor...")
            repository.observeMessages()
                .catch { Log.e("ChatRecentVM", "Akış hatası: ${it.message}") }
                .collect { newMessage ->
                    Log.d("ChatRecentVM", "📩 YENİ MESAJ GELDİ: ${newMessage.content}")
                    handleIncomingMessage(newMessage)
                }
        }
    }

    private fun handleIncomingMessage(message: ChatMessage) {
        val senderId = message.senderId ?: return

        // State'i güncellemek için listeyi kopyalıyoruz (Immutable pattern)
        val updatedAllChats = uiDataState.value.allChats.toMutableList()

        // Mesaj kime ait?
        val isMessageFromMe = (senderId == myUserId)
        val targetUserId = if (isMessageFromMe) message.recipientId else senderId

        // Listede var mı?
        val index = updatedAllChats.indexOfFirst { it.userId == targetUserId }

        if (index != -1) {
            // VARSA: Güncelle ve başa taşı
            val existingChat = updatedAllChats[index]
            val updatedChat = existingChat.copy(
                lastMessage = if (message.type == "IMAGE") "📷 Fotoğraf" else if (message.type == "AUDIO") "🎤 Sesli Mesaj" else message.content,
                timestamp = message.rawDate ?: existingChat.timestamp,
                type = message.type ?: "TEXT",
                unreadCount = existingChat.unreadCount // İstersen burada artırabilirsin
            )
            updatedAllChats.removeAt(index)
            updatedAllChats.add(0, updatedChat)
        } else {
            // YOKSA: Yeni oluştur ve başa ekle
            if (!isMessageFromMe && !message.senderName.isNullOrEmpty()) {
                val newChat = ChatSummary(
                    userId = senderId,
                    nickname = message.senderName,
                    profileIcon = message.senderIcon,
                    lastMessage = if (message.type == "IMAGE") "📷 Fotoğraf" else if (message.type == "AUDIO") "🎤 Sesli Mesaj" else message.content,
                    type = message.type ?: "TEXT",
                    unreadCount = 1,
                    timestamp = message.rawDate ?: ""
                )
                updatedAllChats.add(0, newChat)
            } else {
                // Veri eksikse garanti olsun diye API'den çek
                getChatRecent()
                return
            }
        }

        // Filtreleme mantığı (Arama yapılıyorsa)
        val currentQuery = uiDataState.value.searchQuery
        val updatedVisibleList = if (currentQuery.isBlank()) {
            updatedAllChats
        } else {
            updatedAllChats.filter { it.nickname.contains(currentQuery, ignoreCase = true) }
        }

        updateState {
            copy(
                allChats = updatedAllChats,
                chatRecentList = updatedVisibleList
            )
        }
    }

    private fun filterChats(query: String) {
        val all = uiDataState.value.allChats
        val filtered = if (query.isBlank()) {
            all
        } else {
            all.filter { it.nickname.contains(query, ignoreCase = true) }
        }
        updateState { copy(chatRecentList = filtered, searchQuery = query) }
    }

    private fun fetchBlockedUsers() {
        viewModelScope.launch {
            val response = repository.getBlockedUserList()
            if (response is BaseResponse.Success) {
                updateState { copy(blockedUsers = response.data) }
            }
        }
    }

    private fun deleteChat(chatId: String) {
        viewModelScope.launch {
            val newAllChats = uiDataState.value.allChats.filter { it.userId.toString() != chatId }
            val newRecentList =
                uiDataState.value.chatRecentList.filter { it.userId.toString() != chatId }

            updateState { copy(allChats = newAllChats, chatRecentList = newRecentList) }
            repository.deleteFromChatRecent(chatId)
        }
    }

    private fun unblockUser(userId: Long) {
        viewModelScope.launch {
            val response = repository.takeBackBlockedUser(userId)
            if (response is BaseResponse.Success) {
                val updatedList = uiDataState.value.blockedUsers.filter { it.id != userId }
                updateState { copy(blockedUsers = updatedList) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // DİKKAT: Sadece dinlemeyi durduruyoruz, Socket'i koparmıyoruz!
        messageCollectionJob?.cancel()
    }
}