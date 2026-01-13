package com.wexec.sempati.core.common.api

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.wexec.sempati.MainActivity
import com.wexec.sempati.R
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.auth.repository.AuthRepository
import com.wexec.sempati.feature.main.chat.chatdetail.ChatStateManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            dataStoreManager.saveFcmToken(token)
            try {
                authRepository.updateFcmToken(token)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val data = remoteMessage.data
        val senderIdStr = data["senderId"]
        val senderId = senderIdStr?.toIntOrNull()
        val senderName = data["senderName"]
        val senderIcon = data["senderIcon"]

        // Eğer mesaj geldiğinde sohbet ekranındaysak bildirim gösterme
        if (senderId != null && ChatStateManager.activeRecipientUserId == senderId) {
            return
        }

        val title = remoteMessage.notification?.title ?: data["title"] ?: "Sempati"
        val body = remoteMessage.notification?.body ?: data["body"] ?: "Yeni bir mesajınız var"

        sendNotification(title, body, senderId, senderName, senderIcon, data)
    }

    private fun sendNotification(
        title: String,
        messageBody: String,
        senderId: Int?,
        senderName: String?,
        senderIcon: String?,
        data: Map<String, String>
    ) {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        if (senderId != null) {
            intent.putExtra("navigate_to", "chat_detail")
            intent.putExtra("chat_id", senderId)
            intent.putExtra("chat_name", senderName ?: title)
            intent.putExtra("chat_icon", senderIcon)
        }

        for ((key, value) in data) {
            intent.putExtra(key, value)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            senderId ?: Random.nextInt(),
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val channelId = "sempati_main_channel_v7"
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val vibratePattern = longArrayOf(0, 500, 200, 500)

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVibrate(vibratePattern)

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (notificationManager.getNotificationChannel(channelId) == null) {
                val channel = NotificationChannel(
                    channelId,
                    "Sempati Sohbet Bildirimleri",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Gelen sohbet mesajları için bildirimler"
                    enableLights(true)
                    enableVibration(true)
                    vibrationPattern = vibratePattern
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC

                    val audioAttributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build()
                    setSound(defaultSoundUri, audioAttributes)
                }
                notificationManager.createNotificationChannel(channel)
            }
        }

        val notificationId = senderId ?: Random.nextInt()
        notificationManager.notify(notificationId, notificationBuilder.build())
    }
}