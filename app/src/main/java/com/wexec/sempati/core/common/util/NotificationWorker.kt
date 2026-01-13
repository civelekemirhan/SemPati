package com.wexec.sempati.core.common.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class NotificationWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        sendNotification()
        return Result.success()
    }

    private fun sendNotification() {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "periyodik_bildirim_kanali"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Hatırlatıcı Bildirimleri",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val messages = listOf(
            "Pati Dostların Seni Bekliyor! 🐾" to "Sempati ailesine yeni katılan sevimli dostlarımıza göz atmayı unutma.",
            "Bugün Kimleri Keşfedeceksin? 🐶🐱" to "Yeni videolar ve ilanlar eklendi. Belki de aradığın dost buradadır.",
            "Sempati Zamanı! 🧡" to "Sevimli dostlarını incelemeye kaldığın yerden devam et.",
            "Birinin Kahramanı Olabilirsin 🦸" to "Kayıp veya yuva arayan dostlarımızı gör ve paylaş."
        )

        val (randomTitle, randomContent) = messages.random()

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle(randomTitle)
            .setContentText(randomContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(randomContent))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}