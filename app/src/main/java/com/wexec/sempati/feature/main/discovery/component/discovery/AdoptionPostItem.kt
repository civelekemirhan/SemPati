package com.wexec.sempati.feature.main.discovery.component.discovery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.R

@Composable
fun AdoptionPostItem(
    profileImage: Int = R.drawable.ic_launcher_foreground,
    userName: String = "Kullanıcı Adı",
    animalName: String = "Fido",
    mediaUrls: List<String> = emptyList(),
    adoptionDescription: String = "Açıklama",
    animalAge: String = "-",
    animalBreed: String = "-",
    likeCount: String = "0",
    commentCount: String = "0",
    isLiked: Boolean = false,
    onDmClick: () -> Unit = {},
    onAnimalClick: () -> Unit = {},
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {}
) {
    val themeColor = Color(0xFF388E3C) // Yeşil (Sahiplendirme)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
            .background(Color.White)
    ) {
        // HEADER
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = profileImage),
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = userName, fontWeight = FontWeight.Bold)
            }

            // DM İKONU
            IconButton(onClick = onDmClick) {
                Icon(
                    painter = painterResource(id = R.drawable.messageicon),
                    contentDescription = "DM",
                    tint = themeColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // MEDYA
        Box {
            DiscoveryMediaPager(
                mediaUrls = mediaUrls,
                onItemClick = onAnimalClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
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
        }

        // AKSİYON BAR
        ActionBar(isLiked, likeCount, commentCount, onLikeClick, onCommentClick)

        // BİLGİLER
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            // Özellikler
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { SimpleBadge(animalAge) }
                item { SimpleBadge(animalBreed) }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    ) { append(animalName) }
                    append(" • ")
                    append(adoptionDescription)
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}