package com.wexec.sempati.feature.main.chat.chatdetail

import com.wexec.sempati.core.common.model.ChatMessage

data class ChatUiDataState(
    val messages: List<ChatMessage> = emptyList(),
    val messageInput: String = "",
    val isConnected: Boolean = false,
    val recipientId: Int = -1,
)