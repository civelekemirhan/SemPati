package com.wexec.sempati.feature.main.chat.chat_recent

import com.wexec.sempati.core.common.model.ChatSummary
import com.wexec.sempati.core.common.model.SummaryUser

data class ChatRecentUiDataState(
    val allChats: List<ChatSummary> = emptyList(),
    val chatRecentList: List<ChatSummary> = emptyList(),
    val blockedUsers: List<SummaryUser> = emptyList(),
    val totalUnreadCount: Long = 0,
    val searchQuery: String = "",
    val isBlockedDialogVisible: Boolean = false,
    val isSearchActive: Boolean = false
)