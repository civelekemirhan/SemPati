package com.wexec.sempati

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.wexec.sempati.core.common.GlobalUiViewModel
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.util.NotificationWorker
import com.wexec.sempati.core.common_ui.ExoPlayerProvider
import com.wexec.sempati.core.common_ui.GlobalLoadingOverlay
import com.wexec.sempati.core.common_ui.NoInternetOverlay
import com.wexec.sempati.navigation.SetupNavGraph
import com.wexec.sempati.navigation.util.ChatDetailRoute
import com.wexec.sempati.navigation.util.ProfileDetailRoute
import com.wexec.sempati.ui.theme.SempatiTheme
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val globalViewModel: GlobalUiViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }


        schedulePeriodicNotification(this)

        processIntent(intent)

        setContent {
            SempatiTheme {
                val navController = rememberNavController()
                val isLoading by globalViewModel.isLoading.collectAsStateWithLifecycle()
                val isConnected by globalViewModel.isConnected.collectAsStateWithLifecycle()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val permissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { isGranted ->
                        if (isGranted) Log.d("MainActivity", "Bildirim izni verildi ✅")
                    }
                    LaunchedEffect(Unit) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                CompositionLocalProvider(
                    LocalGlobalUiViewModel provides globalViewModel
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SetupNavGraph(navController = navController)
                        GlobalLoadingOverlay(isVisible = isLoading)
                        NoInternetOverlay(isVisible = !isConnected)
                    }
                }
            }
        }
    }


    fun schedulePeriodicNotification(context: Context) {
        val periodicWorkRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
            12, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "12SaatlikBildirimIsi",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicWorkRequest
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processIntent(intent)
    }

    private fun processIntent(intent: Intent?) {
        if (intent == null) return

        intent.data?.let { uri ->
            handleUriDeepLink(uri)
            return
        }

        val navigateTo = intent.getStringExtra("navigate_to")
        val rawSenderId = intent.getStringExtra("senderId")

        if (navigateTo == "chat_detail" || !rawSenderId.isNullOrEmpty()) {

            val chatId = intent.getIntExtra("chat_id", 0).takeIf { it != 0 }
                ?: rawSenderId?.toIntOrNull() ?: 0

            val chatName = intent.getStringExtra("chat_name")
                ?: intent.getStringExtra("senderName")
                ?: ""

            val chatIcon = intent.getStringExtra("chat_icon")
                ?: intent.getStringExtra("senderIcon")
                ?: ""

            if (chatId != 0) {
                globalViewModel.setPendingDeepLink(
                    ChatDetailRoute(chatId, chatName, chatIcon)
                )

                intent.removeExtra("navigate_to")
                intent.removeExtra("senderId")
                intent.removeExtra("chat_id")
            }
        }
    }

    private fun handleUriDeepLink(uri: android.net.Uri) {
        if (uri.scheme == "sempati") {
            when (uri.host) {
                "chat" -> {
                    val segments = uri.pathSegments
                    if (segments.size >= 3) {
                        try {
                            val id = segments[0].toIntOrNull()
                            val name =
                                URLDecoder.decode(segments[1], StandardCharsets.UTF_8.toString())
                            val icon =
                                URLDecoder.decode(segments[2], StandardCharsets.UTF_8.toString())

                            if (id != null) {
                                globalViewModel.setPendingDeepLink(
                                    ChatDetailRoute(id, name, icon)
                                )
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                "profile" -> {
                    val segments = uri.pathSegments
                    if (segments.isNotEmpty()) {
                        val userId = segments[0].toIntOrNull()
                        if (userId != null) {
                            globalViewModel.setPendingProfileDeepLink(
                                ProfileDetailRoute(userId)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ExoPlayerProvider.release()
    }
}