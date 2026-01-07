package com.wexec.sempati.feature.main.discovery.component.reels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.feature.main.discovery.component.discovery.MediaItemView
import com.wexec.sempati.feature.main.discovery.component.discovery.isVideoUrl

// 🔥 ANA LAYOUT BİLEŞENİ
@Composable
fun GenericReelLayout(
    post: PostItem,
    isCurrentPage: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onDmClick: () -> Unit,
    contentSection: @Composable () -> Unit // Değişen içerik kısmı (Textler)
) {
    ReelBackground(mediaUrls = post.mediaUrls ?: emptyList(), shouldPlay = isCurrentPage) {

        // SOL ALT: İÇERİK (Yazılar, Kullanıcı Adı vb.)
        Column(modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(bottom = 30.dp)) {
            contentSection()
        }

        // SAĞ ALT: AKSİYONLAR (Like, Comment, DM Butonları)
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            ReelActionColumn(
                post = post,
                onLikeClick = onLikeClick,
                onCommentClick = onCommentClick,
                onDmClick = onDmClick
            )
        }
    }
}

// 🔥 ARKA PLAN VE MEDYA OYNATICI
@Composable
fun ReelBackground(
    mediaUrls: List<String>,
    shouldPlay: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { mediaUrls.size })

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)) {

        // --- 1. MEDYA KONTROLÜ (Siyah Ekran Fix) ---
        if (mediaUrls.isEmpty()) {
            // Eğer medya yoksa şık bir gradient arka plan göster
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF2C3E50), // Koyu Mavi
                                Color(0xFF000000)  // Siyah
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Ortaya silik bir ikon
                Icon(
                    imageVector = Icons.Default.ImageNotSupported,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.size(100.dp)
                )
            }
        } else {
            // Medya varsa oynatıcıyı göster
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val url = mediaUrls[page]
                val isVideo = isVideoUrl(url)
                val playThisMedia = shouldPlay && (pagerState.currentPage == page)

                MediaItemView(
                    url = url,
                    isVideo = isVideo,
                    shouldPlay = playThisMedia,
                    onItemClick = {}
                )
            }
        }

        // --- 2. GÖLGE KATMANI (Yazıların Okunması İçin) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
        )

        // --- 3. PAGER INDICATOR (Çoklu Medya Varsa) ---
        if (mediaUrls.size > 1) {
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(mediaUrls.size) { iteration ->
                    val color =
                        if (pagerState.currentPage == iteration) Color.White else Color.Gray.copy(
                            alpha = 0.5f
                        )
                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(6.dp)
                    )
                }
            }
        }

        // --- 4. İÇERİĞİ ÇİZ ---
        content()
    }
}

// 🔥 SAĞ TARAFTAKİ BUTONLAR
@Composable
fun ReelActionColumn(
    post: PostItem,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onDmClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(end = 12.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Kalp İkonu
        val heartIcon =
            if (post.isLiked) R.drawable.reshot_icon_heart_nz4p6xs2bv else R.drawable.heart_thin_icon
        val heartTint = if (post.isLiked) Color.Red else Color.White

        ReelIconAction(
            iconId = heartIcon,
            text = (post.likeCount ?: 0).toString(),
            tint = heartTint,
            onClick = onLikeClick
        )

        // Yorum İkonu
        ReelIconAction(
            iconId = R.drawable.speech_bubble_line_icon,
            text = (post.comments?.size ?: 0).toString(),
            onClick = onCommentClick
        )

        // Mesaj İkonu
        ReelIconAction(
            iconId = R.drawable.messageicon,
            text = "Mesaj",
            onClick = onDmClick
        )
    }
}

// 🔥 TEKİL BUTON TASARIMI
@Composable
fun ReelIconAction(
    iconId: Int,
    text: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(id = iconId),
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(32.dp)
                .clickable { onClick() }
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (text.isNotEmpty()) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}