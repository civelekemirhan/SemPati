package com.wexec.sempati.feature.main.component.discovery

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.wexec.sempati.R

@Composable
fun DiscoveryPostItem(
    profileImage: Int = R.drawable.ic_launcher_foreground,
    userName: String = "Emirhan Civelek",
    postImage: String = "",
    description: String = "Bugün \"çokbilmiş\" ile mükemmel bir gün geçirdik.",
    likeCount: String = "0",
    commentCount: String = "0",
    isLiked: Boolean = false,
    onProfileClick: () -> Unit = {},
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Üst Bilgi Çubuğu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Profil ve İsim
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onProfileClick() }
                ) {
                    Image(
                        painter = painterResource(id = profileImage),
                        contentDescription = null,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Menü ikonu (kendi drawable'un)
                Image(
                    painter = painterResource(id = R.drawable.reshot_icon_menu_6wndmfbcr9_10d9f), // kendi XML drawable
                    contentDescription = "menu",
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { /* menu aksiyonu */ }
                )
            }

            // Post Görseli
            AsyncImage(
                model = postImage,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
                contentScale = ContentScale.Crop
            )

            // Aksiyon Çubuğu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Beğeni ikonu
                Image(
                    painter = painterResource(id = if (isLiked) R.drawable.reshot_icon_heart_nz4p6xs2bv else R.drawable.heart_thin_icon),
                    contentDescription = "Beğen",
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { onLikeClick() }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = likeCount, style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.width(16.dp))

                // Yorum ikonu
                Image(
                    painter = painterResource(id = R.drawable.speech_bubble_line_icon),
                    contentDescription = "Yorum",
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { onCommentClick() }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = commentCount, style = MaterialTheme.typography.bodyMedium)
            }

            // Açıklama
            Text(
                text = description,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewDiscoveryPostItem() {
    DiscoveryPostItem(
        postImage = "https://picsum.photos/id/250/800/1200",
        likeCount = "1.5K",
        commentCount = "45"
    )
}