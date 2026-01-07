package com.wexec.sempati.feature.main.chat.chat_recent

sealed interface ChatRecentIntent {
    data object Refresh : ChatRecentIntent
    data class DeleteChat(val chatId: String) : ChatRecentIntent

    data class SearchQueryChanged(val query: String) : ChatRecentIntent
    data class ToggleSearch(val isActive: Boolean) : ChatRecentIntent

    data object ShowBlockedUsers : ChatRecentIntent
    data object HideBlockedUsers : ChatRecentIntent
    data class UnblockUser(val userId: Long) : ChatRecentIntent
}