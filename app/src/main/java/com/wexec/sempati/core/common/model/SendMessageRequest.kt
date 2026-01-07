package com.wexec.sempati.core.common.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


data class SendMessageRequest(
    @SerializedName("recipientId")
    val recipientId: Int,

    @SerializedName("senderId")
    val senderId: Int,

    @SerializedName("content")
    val content: String,

    @SerializedName("type")
    val type: String = "TEXT"
)