package com.wexec.sempati.feature.main.discovery.component.discovery

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wexec.sempati.core.common_ui.VideoPlayer

@Composable
fun DiscoveryMediaPager(
    mediaUrls: List<String>,
    onItemClick: () -> Unit,
    onDoubleTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (mediaUrls.isEmpty()) return

    val pagerState = rememberPagerState { mediaUrls.size }
    val isSettled = !pagerState.isScrollInProgress

    Box(modifier = modifier.clipToBounds()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 0
        ) { page ->
            val url = mediaUrls[page]
            val isVideo = isVideoUrl(url)
            val shouldPlay = (pagerState.currentPage == page) && isSettled

            MediaItemView(
                url = url,
                isVideo = isVideo,
                shouldPlay = shouldPlay,
                onItemClick = onItemClick,
                onDoubleTap = onDoubleTap
            )
        }

        if (mediaUrls.size > 1) {
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(mediaUrls.size) { iteration ->
                    val color =
                        if (pagerState.currentPage == iteration) Color.White else Color.White.copy(
                            alpha = 0.5f
                        )
                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MediaItemView(
    url: String,
    isVideo: Boolean,
    shouldPlay: Boolean,
    onItemClick: () -> Unit,
    onDoubleTap: () -> Unit // 🔥 EKLENDİ
) {
    var isUserPaused by remember { mutableStateOf(false) }
    var isVideoRendered by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        onDoubleTap()
                    },
                    onTap = {
                        if (isVideo) {
                            isUserPaused = !isUserPaused
                        } else {
                            onItemClick()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(url)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (isVideo) {
            if (shouldPlay) {
                VideoPlayer(
                    uri = Uri.parse(url),
                    shouldPlay = !isUserPaused,
                    onRenderedFirstFrame = {
                        isVideoRendered = true
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                isVideoRendered = false
                isUserPaused = false
            }

            if (isVideoRendered && isUserPaused) {
                Icon(
                    Icons.Default.PlayCircle,
                    null,
                    tint = Color.White.copy(0.8f),
                    modifier = Modifier.size(64.dp)
                )
            }

            if (!shouldPlay) {
                Icon(
                    Icons.Default.Videocam, null, tint = Color.White.copy(0.8f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(24.dp)
                )
            }
        }
    }
}

fun isVideoUrl(url: String): Boolean {
    val lower = url.lowercase()
    return lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.contains("video") || lower.endsWith(
        ".m3u8"
    )
}