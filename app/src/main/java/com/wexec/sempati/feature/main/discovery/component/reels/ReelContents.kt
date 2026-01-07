package com.wexec.sempati.feature.main.discovery.component.reels


import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wexec.sempati.feature.main.discovery.component.FeatureItem // Ortak bileşenden import

// Standart Post Alt Bilgi İçeriği
@Composable
fun StandartReelContent(
    profileImage: Int,
    userName: String,
    description: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)

    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { /* onProfileClick() */ }
        ) {
            Image(
                painter = painterResource(id = profileImage),
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "@$userName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(4.dp))


        Text(
            text = description,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Hayvan Postları (Kayıp, Sahiplenme, Bakıcı) Ortak Alt Bilgi İçeriği
@Composable
fun AnimalReelContent(
    profileImage: Int,
    userName: String,
    description: String,
    animalName: String,
    features: List<Pair<Int, String>> // Ikon ID'si ve metin
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)

    ) {
        // Profil ve İsim
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = profileImage),
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "@$userName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "• @$animalName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFFFA726) // Turuncu Vurgu
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Açıklama
        Text(
            text = description,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))


        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            features.forEach { (iconId, text) ->
                // FeatureItem'ı beyaz renklerle çağırıyoruz.
                FeatureItem(
                    iconId = iconId,
                    text = text,
                    textColor = Color.White,
                    iconColor = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}