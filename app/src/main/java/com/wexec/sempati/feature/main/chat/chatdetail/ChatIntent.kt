sealed class ChatIntent {
    object InitializeSocket : ChatIntent()
    object DisconnectSocket : ChatIntent()
    data class SetRecipient(val recipientId: Int) : ChatIntent()
    data class SendMessage(val content: String) : ChatIntent()
    data class InputChanged(val text: String) : ChatIntent()
    data class SendImage(val file: java.io.File) : ChatIntent()
    data class DeleteMessage(val messageId: Long) : ChatIntent()
    data class SendAudio(val file: java.io.File) : ChatIntent()

    object BlockUser : ChatIntent()
}