package com.wexec.sempati.feature.main.discovery.component.discovery

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PetDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DoubleTapHeartAnimation(
    showHeart: Boolean,
    onAnimationEnd: () -> Unit
) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(showHeart) {
        if (showHeart) {
            launch {
                scale.animateTo(
                    1.2f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )
                scale.animateTo(1f)
            }
            launch {
                alpha.animateTo(1f, tween(200))
                delay(500)
                alpha.animateTo(0f, tween(200))
                onAnimationEnd()
            }
        } else {
            scale.snapTo(0f)
            alpha.snapTo(0f)
        }
    }

    if (showHeart || alpha.value > 0f) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.reshot_icon_heart_nz4p6xs2bv), // Dolu kalp ikonu
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(100.dp)
                    .graphicsLayer(
                        scaleX = scale.value,
                        scaleY = scale.value,
                        alpha = alpha.value,
                        shadowElevation = 10f
                    )
            )
        }
    }
}

@Composable
fun PetTagRow(
    pets: List<PetDto>,
    themeColor: Color,
    onPetClick: (Long) -> Unit
) {
    if (pets.isNotEmpty()) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(pets) { pet ->
                val name = pet.name ?: "İsimsiz"
                val breed = pet.breed ?: pet.genus ?: ""
                val age = pet.age?.let { "$it Yaş" } ?: ""

                val displayText = listOf(name, breed, age)
                    .filter { it.isNotEmpty() }
                    .joinToString(" • ")

                Surface(
                    color = themeColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { pet.id?.let { onPetClick(it) } }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = themeColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = displayText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PostActionBar(
    isLiked: Boolean,
    likeCount: String,
    commentCount: String,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onLikeCountClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val heartIcon =
            if (isLiked) R.drawable.reshot_icon_heart_nz4p6xs2bv else R.drawable.heart_thin_icon
        val heartTint = if (isLiked) Color.Red else Color.Black

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onLikeClick() }
        ) {
            Icon(
                painter = painterResource(id = heartIcon),
                contentDescription = "Beğen",
                tint = heartTint,
                modifier = Modifier.size(28.dp)
            )
            if (likeCount != "0") {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    modifier = Modifier.clickable { onLikeCountClick() },
                    text = likeCount,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onCommentClick() }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.speech_bubble_line_icon),
                contentDescription = "Yorum",
                tint = Color.Black,
                modifier = Modifier.size(26.dp)
            )
            if (commentCount != "0") {
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = commentCount, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun PostHeader(
    profileImage: Int,
    userName: String,
    themeColor: Color,
    onDmClick: () -> Unit,
    onProfileClick: () -> Unit = {}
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
            modifier = Modifier.clickable { onProfileClick() }) {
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
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        IconButton(onClick = onDmClick) {
            Icon(
                painter = painterResource(id = R.drawable.messageicon),
                contentDescription = "DM",
                tint = themeColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}