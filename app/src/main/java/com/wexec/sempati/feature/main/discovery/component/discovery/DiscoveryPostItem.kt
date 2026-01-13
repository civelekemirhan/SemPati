package com.wexec.sempati.feature.main.discovery.component.discovery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PetDto

@Composable
fun DiscoveryPostItem(
    profileImage: Int = R.drawable.ic_launcher_foreground,
    userName: String = "Kullanıcı Adı",
    mediaUrls: List<String> = emptyList(),
    pets: List<PetDto> = emptyList(),
    description: String = "Açıklama",
    likeCount: String = "0",
    commentCount: String = "0",
    isLiked: Boolean = false,
    onProfileClick: () -> Unit = {},
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {},
    onDmClick: () -> Unit = {},
    onPetClick: (Long) -> Unit = {},
    onMediaClick: () -> Unit = {},
    onLikeCountClick: () -> Unit = {}
) {

    val themeColor = Color.Black
    var showHeartAnim by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
            .background(Color.White)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onProfileClick() }
            ) {
                Image(
                    painter = painterResource(id = profileImage),
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = userName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            IconButton(onClick = onDmClick) {
                Icon(
                    painter = painterResource(id = R.drawable.messageicon),
                    contentDescription = "DM",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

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

            if (showHeartAnim) { // 🔥 if kontrolü ekledim, gereksiz render olmasın
                DoubleTapHeartAnimation(showHeart = showHeartAnim) {
                    showHeartAnim = false
                }
            }
        }

        // --- AKSİYONLAR (Like & Comment) ---
        // Ortak bileşeni kullanıyoruz
        PostActionBar(
            isLiked = isLiked,
            likeCount = likeCount,
            commentCount = commentCount,
            onLikeClick = onLikeClick,
            onCommentClick = onCommentClick,
            onLikeCountClick = onLikeCountClick
        )

        PetTagRow(
            pets = pets,
            themeColor = Color.DarkGray,
            onPetClick = onPetClick
        )

        if (description.isNotEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
        }
    }
}