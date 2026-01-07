package com.wexec.sempati.core.common.model

import com.google.gson.annotations.SerializedName

data class ChatMessageDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("chatId")
    val chatId: String?,

    @SerializedName("senderId")
    val senderId: Int,

    @SerializedName("recipientId")
    val recipientId: Int,

    @SerializedName("content")
    val content: String?,

    @SerializedName("type")
    val type: String?,

    @SerializedName("timestamp")
    val timestamp: String?,

    @SerializedName("read")
    val isRead: Boolean
)

data class SocketMessageDto(
    @SerializedName("messageId")
    val messageId: Long,
    @SerializedName("content")
    val content: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("timestamp")
    val timestamp: String,
    @SerializedName("senderId")
    val senderId: Int,
    @SerializedName("senderName")
    val senderName: String,
    @SerializedName("senderIcon")
    val senderIcon: String,
)