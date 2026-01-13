package com.wexec.sempati.feature.main.discovery.component.discovery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PetDto

@Composable
fun AdoptionPostItem(
    profileImage: Int = R.drawable.ic_launcher_foreground,
    userName: String = "Kullanıcı Adı",
    mediaUrls: List<String> = emptyList(),
    pets: List<PetDto> = emptyList(),
    description: String = "Açıklama",
    likeCount: String = "0",
    commentCount: String = "0",
    isLiked: Boolean = false,
    onDmClick: () -> Unit = {},
    onPetClick: (Long) -> Unit = {},
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {},
    onMediaClick: () -> Unit = {},
    onLikeCountClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val themeColor = Color(0xFFFF9999) // Soft Kırmızı/Pembe
    var showHeartAnim by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
            .background(Color.White)
    ) {
        PostHeader(profileImage, userName, themeColor, onDmClick, onProfileClick)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (!isLiked) onLikeClick()
                            showHeartAnim = true
                        },
                        onTap = { onMediaClick() }
                    )
                }
        ) {
            DiscoveryMediaPager(
                mediaUrls = mediaUrls,
                onItemClick = {},
                onDoubleTap = {
                    if (!isLiked) onLikeClick()
                    showHeartAnim = true
                },
                modifier = Modifier.matchParentSize()
            )

            Text(
                text = "YUVA ARIYOR",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .background(themeColor, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )

            DoubleTapHeartAnimation(showHeart = showHeartAnim) { showHeartAnim = false }
        }

        PostActionBar(
            isLiked,
            likeCount,
            commentCount,
            onLikeClick,
            onCommentClick,
            onLikeCountClick
        )

        // Çoklu Pet Listesi
        PetTagRow(pets = pets, themeColor = themeColor, onPetClick = onPetClick)

        if (description.isNotEmpty()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}