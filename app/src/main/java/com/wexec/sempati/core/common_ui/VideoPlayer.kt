package com.wexec.sempati.core.common_ui

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    uri: android.net.Uri,
    shouldPlay: Boolean = true,
    onRenderedFirstFrame: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val exoPlayer = remember { ExoPlayerProvider.get(context) }

    LaunchedEffect(uri, shouldPlay) {
        if (shouldPlay) {
            ExoPlayerProvider.play(context, uri.toString())
        } else {
            if (exoPlayer.currentMediaItem?.localConfiguration?.uri == uri) {
                ExoPlayerProvider.pause()
            }
        }
    }

    DisposableEffect(shouldPlay) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                super.onRenderedFirstFrame()
                onRenderedFirstFrame()
            }
        }

        if (shouldPlay) {
            exoPlayer.addListener(listener)
        }

        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (exoPlayer.currentMediaItem?.localConfiguration?.uri == uri) {
                ExoPlayerProvider.pause()
            }
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { playerView ->
            if (shouldPlay) {
                playerView.player = exoPlayer
            } else {
                playerView.player = null
            }
        }
    )
}