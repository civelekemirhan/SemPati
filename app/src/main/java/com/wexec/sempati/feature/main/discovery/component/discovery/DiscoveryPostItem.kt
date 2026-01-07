package com.wexec.sempati.feature.main.discovery.component.discovery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.wexec.sempati.R

@Composable
fun DiscoveryPostItem(
    profileImage: Int = R.drawable.ic_launcher_foreground,
    userName: String = "Kullanıcı Adı",
    mediaUrls: List<String> = emptyList(),
    description: String = "Açıklama",
    likeCount: String = "0",
    commentCount: String = "0",
    isLiked: Boolean = false,
    onProfileClick: () -> Unit = {},
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {},
    onDmClick: () -> Unit = {} // Yeni parametre eklendi
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
            .background(Color.White)
    ) {
        // --- HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Profil Resmi ve İsim (Tıklanabilir)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onProfileClick() } // Profile gitme aksiyonu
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

            // DM (Mesaj) İkonu - Menü yerine geldi
            IconButton(onClick = onDmClick) {
                Icon(
                    painter = painterResource(id = R.drawable.messageicon),
                    contentDescription = "DM",
                    tint = Color.Black, // Normal post olduğu için Siyah
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // --- MEDYA ---
        DiscoveryMediaPager(
            mediaUrls = mediaUrls,
            onItemClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )

        // --- AKSİYONLAR (Like & Comment) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val heartIcon =
                if (isLiked) R.drawable.reshot_icon_heart_nz4p6xs2bv else R.drawable.heart_thin_icon
            val heartTint = if (isLiked) Color.Red else Color.Black

            Icon(
                painter = painterResource(id = heartIcon),
                contentDescription = "Beğen",
                tint = heartTint,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onLikeClick() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                painter = painterResource(id = R.drawable.speech_bubble_line_icon),
                contentDescription = "Yorum",
                tint = Color.Black,
                modifier = Modifier
                    .size(26.dp)
                    .clickable { onCommentClick() }
            )
        }

        // --- LIKES & AÇIKLAMA ---
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            if (likeCount != "0") {
                Text(
                    text = "$likeCount beğeni",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
        }
    }
}