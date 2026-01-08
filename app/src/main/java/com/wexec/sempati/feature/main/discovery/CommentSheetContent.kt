package com.wexec.sempati.feature.main.discovery.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.CommentDto
import com.wexec.sempati.core.common.model.UserIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheetContent(
    comments: List<CommentDto>,
    currentUserId: Long, // EKLENDİ: Kimin yorumu olduğunu anlamak için
    onSendComment: (String) -> Unit,
    onDeleteComment: (Long) -> Unit // EKLENDİ: Silme işlemi için callback
) {
    var commentText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Yeni yorum gelince listeyi en aşağı kaydır
    LaunchedEffect(comments.size) {
        if (comments.isNotEmpty()) {
            listState.animateScrollToItem(comments.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(bottom = 16.dp)
    ) {
        // --- Başlık ---
        Text(
            text = "Yorumlar",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 12.dp)
        )

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

        // --- Yorum Listesi ---
        if (comments.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Henüz yorum yok.", color = Color.Gray, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Sohbeti başlatan sen ol.", color = Color.LightGray, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(comments) { comment ->
                    CommentItem(
                        comment = comment,
                        currentUserId = currentUserId,
                        onDeleteClick = { onDeleteComment(comment.id ?: -1L) }
                    )
                }
            }
        }

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

        // --- Input Alanı ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.Bottom
        ) {
            TextField(
                value = commentText,
                onValueChange = { commentText = it },
                placeholder = { Text("Yorum ekle...", fontSize = 14.sp, color = Color.Gray) },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF5F5F5),
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF964880)
                ),
                maxLines = 4,
                minLines = 1,
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            val isEnabled = commentText.isNotBlank()
            IconButton(
                onClick = {
                    if (isEnabled) {
                        onSendComment(commentText)
                        commentText = ""
                    }
                },
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .background(
                        if (isEnabled) Color(0xFF964880) else Color.LightGray.copy(alpha = 0.3f),
                        CircleShape
                    )
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Gönder",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CommentItem(
    comment: CommentDto,
    currentUserId: Long,
    onDeleteClick: () -> Unit
) {
    val iconSelector = UserIcon.entries
        .find { it.displayName == comment.user?.profileIcon }
        ?.iconResId ?: R.drawable.anonim

    // Yorum sahibi ben miyim kontrolü
    val isMyComment = comment.user?.id == currentUserId

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Profil Resmi
        Image(
            painter = painterResource(id = iconSelector),
            contentDescription = null,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .border(0.5.dp, Color.LightGray, CircleShape)
        )

        Spacer(modifier = Modifier.width(10.dp))

        // İsim ve Yorum Metni (Weight vererek kalan alanı kaplamasını sağlıyoruz)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.user?.nickname ?: "Anonim",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                if (!comment.createdAt.isNullOrEmpty()) {
                    Text(
                        text = comment.createdAt.take(10),
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = comment.text ?: "",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Color.DarkGray
            )
        }

        // Çöp Kutusu İkonu (Sadece benim yorumumsa göster)
        if (isMyComment) {
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .size(24.dp) // İkonun tıklama alanı boyutu
                    .padding(top = 2.dp) // Biraz hizalama
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Sil",
                    tint = Color.Gray.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}