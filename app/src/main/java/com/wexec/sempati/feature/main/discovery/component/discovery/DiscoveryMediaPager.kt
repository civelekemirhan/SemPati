package com.wexec.sempati.feature.main.discovery.component.discovery

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
    modifier: Modifier = Modifier
) {
    if (mediaUrls.isEmpty()) return

    val pagerState = rememberPagerState { mediaUrls.size }
    // Scroll durduysa videoyu yükle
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
                onItemClick = onItemClick
            )
        }

        // Nokta Göstergesi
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
    onItemClick: () -> Unit
) {
    var isUserPaused by remember { mutableStateOf(false) }
    var isVideoRendered by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { if (isVideo) isUserPaused = !isUserPaused else onItemClick() },
        contentAlignment = Alignment.Center
    ) {
        // KATMAN 1: KAPAK RESMİ (Thumbnail)
        // Video olsa bile bu resim en altta hep durur.
        // Böylece video yüklenirken siyah ekran yerine bu resmi görürüz.
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(url) // Coil video url'sinden thumbnail üretebilir (VideoFrameDecoder varsa)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // KATMAN 2: VİDEO OYNATICI
        if (isVideo) {
            // Eğer oynatma sırası bendeyse ve kullanıcı durdurmadıysa Player'ı koy
            if (shouldPlay) {
                // VideoPlayer artık onRenderedFirstFrame parametresini kabul ediyor
                VideoPlayer(
                    uri = Uri.parse(url),
                    shouldPlay = !isUserPaused,
                    onRenderedFirstFrame = {
                        isVideoRendered = true // Video hazır!
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Scroll yapılıyorsa veya sıra bende değilse
                isVideoRendered = false
                isUserPaused = false
            }

            // KATMAN 3: İKONLAR
            // Video render edildi ve kullanıcı elle durdurduysa Play ikonu göster
            if (isVideoRendered && isUserPaused) {
                Icon(
                    Icons.Default.PlayCircle,
                    null,
                    tint = Color.White.copy(0.8f),
                    modifier = Modifier.size(64.dp)
                )
            }

            // Henüz oynamıyorsa (Scroll sırasında) sağ üste video ikonu koy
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