package com.wexec.sempati.core.common.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


@Serializable
data class ChatSummary(
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("nickname")
    val nickname: String,
    @SerializedName("profileIcon")
    val profileIcon: String?,
    @SerializedName("lastMessage")
    val lastMessage: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("unreadCount")
    val unreadCount: Int,
    @SerializedName("timestamp")
    val timestamp: String
)
