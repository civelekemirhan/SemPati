package com.wexec.sempati.core.common.model


import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ChatMessage(
    val id: Long? = null,
    val messageId: Long? = null,
    val chatId: String? = null,
    val senderId: Int? = null,
    val recipientId: Int? = null,
    val content: String = "",
    val type: String? = null,
    val rawDate: String = "",
    val timeFormatted: String = "",
    val isRead: Boolean? = null,
    val senderName: String? = null,
    val senderIcon: String? = null,
    val isFromMe: Boolean = false
)


@RequiresApi(Build.VERSION_CODES.O)
fun ChatMessageDto.toDomain(myUserId: Int): ChatMessage {
    return ChatMessage(
        id = id,
        chatId = chatId,
        senderId = senderId,
        recipientId = recipientId,
        content = content.orEmpty(),
        type = type,
        rawDate = timestamp.orEmpty(),
        timeFormatted = formatTimestamp(timestamp),
        isRead = isRead,
        isFromMe = senderId == myUserId
    )
}


@RequiresApi(Build.VERSION_CODES.O)
fun SocketMessageDto.toDomain(myUserId: Int): ChatMessage {
    return ChatMessage(
        messageId = messageId,
        senderId = senderId,
        content = content,
        type = type,
        rawDate = timestamp,
        timeFormatted = formatTimestamp(timestamp),
        senderName = senderName,
        senderIcon = senderIcon,
        isFromMe = senderId == myUserId
    )
}

@RequiresApi(Build.VERSION_CODES.O)
fun ChatMessage.getHeaderDate(): String {
    if (rawDate.isEmpty()) return "Bugün"

    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val msgDate = LocalDateTime.parse(rawDate, formatter).toLocalDate()
        val today = LocalDate.now()

        when {
            msgDate.isEqual(today) -> "Bugün"
            msgDate.isEqual(today.minusDays(1)) -> "Dün"
            else -> msgDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr")))
        }
    } catch (e: Exception) {
        "Bugün"
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatTimestamp(timestamp: String?): String {
    if (timestamp.isNullOrEmpty()) return ""
    return try {
        val inputFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val date = LocalDateTime.parse(timestamp, inputFormatter)

        val outputFormatter =
            DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        date.format(outputFormatter)
    } catch (e: Exception) {
        Log.d("TAG", e.message.toString())
        ""
    }
}
