package com.wexec.sempati.feature.main.profile.components

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.QrCode2 // 🔥 QR İkonu Import edildi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.ui.theme.robotoFontFamily

@Composable
fun AnimatedTopBar(
    isCollapsed: Boolean,
    userName: String,
    userAvatar: String,
    onLogoutClick: (() -> Unit)? = null,
    onAddPetClick: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    onQrClick: (() -> Unit)? = null,
    onChatClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isCollapsed) Color.White else Color.Transparent
    val elevation = if (isCollapsed) 4.dp else 0.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .zIndex(10f)
            .background(backgroundColor)
            .shadow(elevation)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.Black
                    )
                }
            }

            AnimatedVisibility(
                visible = isCollapsed,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconSelector = UserIcon.entries
                        .find { it.displayName == userAvatar }
                        ?.iconResId ?: R.drawable.anonim

                    Image(
                        painter = painterResource(id = iconSelector),
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = userName,
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {

            if (onQrClick != null) {
                IconButton(onClick = onQrClick) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "QR Kod",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (onAddPetClick != null) {
                IconButton(onClick = onAddPetClick) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Pet Ekle",
                        tint = Color(0xFF964880),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (onChatClick != null) {
                IconButton(onClick = onChatClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Sohbet Et",
                        tint = Color.Black
                    )
                }
            }

            if (onLogoutClick != null) {
                IconButton(onClick = onLogoutClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Çıkış Yap",
                        tint = if (isCollapsed) Color.Red else Color.Gray
                    )
                }
            }
        }
    }
}