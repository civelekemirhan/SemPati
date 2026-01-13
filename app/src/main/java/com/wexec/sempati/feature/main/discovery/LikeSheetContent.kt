package com.wexec.sempati.feature.main.discovery.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.LikeDto
import com.wexec.sempati.core.common.model.UserIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LikeSheetContent(
    likes: List<LikeDto>,
    currentUserId: Long,
    onUserClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 16.dp)
    ) {
        Text(
            text = "Beğenmeler",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 12.dp)
        )

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

        if (likes.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Henüz beğeni yok.",
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "İlk beğenen sen olabilirsin!",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(likes) { like ->
                    LikeItem(
                        likeDto = like,
                        currentUserId = currentUserId,
                        onUserClick = onUserClick
                    )
                }
            }
        }
    }
}

@Composable
fun LikeItem(
    likeDto: LikeDto,
    currentUserId: Long,
    onUserClick: (Long) -> Unit
) {
    val user = likeDto.user
    val iconSelector = UserIcon.entries
        .find { it.displayName == user?.profileIcon }
        ?.iconResId ?: R.drawable.anonim

    val isMe = user?.id == currentUserId

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { user?.id?.let { onUserClick(it) } },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconSelector),
            contentDescription = null,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(0.5.dp, Color.LightGray, CircleShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user?.nickname ?: "Anonim",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black
                )

                if (isMe) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(Sen)",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }

            if (!user?.bio.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = user.bio,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

    }
}