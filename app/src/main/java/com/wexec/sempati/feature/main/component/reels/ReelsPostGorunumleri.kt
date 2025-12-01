package com.wexec.sempati.feature.main.component.reels

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape // Gerekli import
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp // Gerekli import
import coil.compose.AsyncImage
import com.wexec.sempati.R
import com.wexec.sempati.feature.main.component.data.*
import kotlin.math.absoluteValue // Gerekli import

// Ortak Reel Arkaplan Görselini Sunar (Şimdi birden fazla resim alıyor)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelBackground(imageUrls: List<String>, content: @Composable BoxScope.() -> Unit) {
    val pagerState = rememberPagerState(pageCount = { imageUrls.size })

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)) {

        // YATAY KAYDIRILABİLİR GALERİ
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            AsyncImage(
                model = imageUrls[page],
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Sayfa geçişlerine hafif perspektif efekti ekler
                        val pageOffset = (
                                (pagerState.currentPage - page) + pagerState
                                    .currentPageOffsetFraction
                                ).absoluteValue
                        alpha = lerp(
                            start = 0.5f,
                            stop = 1f,
                            fraction = 1f - pageOffset.coerceIn(0f, 1f)
                        )
                    },
                contentScale = ContentScale.Crop,
                alpha = 0.8f // Hafif karartma
            )
        }

        // GÖSTERGE NOKTALARI (Birden fazla resim varsa)
        if (imageUrls.size > 1) {
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 80.dp), // Logo/Başlığın altına konumlandırıldı
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(imageUrls.size) { iteration ->
                    val color =
                        if (pagerState.currentPage == iteration) Color.White else Color.Gray.copy(
                            alpha = 0.5f
                        )
                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(6.dp)
                    )
                }
            }
        }

        content()
    }
}

// ------------------------
// 1. KAYIP İLANI İÇİN ÖZEL REELS LAYOUT
// ------------------------
@Composable
fun LostPostReelLayout(post: LostPost) {
    ReelBackground(imageUrls = post.imageUrls) { // GÜNCELLENDİ: List<String> kullanılır

        TvLogoOnly(text = "KAYIP İLANI")

        // Alt Bilgi İçeriği
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 70.dp)
        ) {
            AnimalReelContent(
                profileImage = post.profileImage,
                userName = post.username,
                description = post.description,
                animalName = post.animalName,
                features = listOf(
                    Pair(R.drawable.ic_launcher_background, "Son Konum")
                )
            )
        }

        // Sağdaki Aksiyon Butonları
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            ReelIconAction(icon = Icons.Default.LocationOn, text = "Konum")
            ReelIconAction(icon = Icons.Default.Send, text = "Mesaj")
        }
    }
}

// ------------------------
// 2. SAHİPLENDİRME İLANI İÇİN ÖZEL REELS LAYOUT
// ------------------------
@Composable
fun AdoptionPostReelLayout(post: AdoptionPost) {
    ReelBackground(imageUrls = post.imageUrls) { // GÜNCELLENDİ: List<String> kullanılır

        TvLogoOnly(text = "SAHİPLEN")

        // Alt Bilgi İçeriği
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 70.dp)
        ) {
            AnimalReelContent(
                profileImage = post.profileImage,
                userName = post.username,
                description = post.description,
                animalName = post.animalName,
                features = listOf(
                    Pair(R.drawable.takvimicon, post.animalAge),
                    Pair(R.drawable.catanddogicon, post.animalBreed),
                    Pair(R.drawable.vaccineicon, post.animalVaccineStatus)
                )
            )
        }

        // Sağdaki Aksiyon Butonları
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {

            ReelIconAction(icon = Icons.Default.Send, text = "Mesaj")
        }
    }
}

// ------------------------
// 3. BAKICI İSTEĞİ İÇİN ÖZEL REELS LAYOUT
// ------------------------
@Composable
fun CaretakerPostReelLayout(post: CaretakerRequestPost) {
    ReelBackground(imageUrls = post.imageUrls) { // GÜNCELLENDİ: List<String> kullanılır

        TvLogoOnly(text = "BAKICI İSTEĞİ")

        // Alt Bilgi İçeriği
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 70.dp)
        ) {
            AnimalReelContent(
                profileImage = post.profileImage,
                userName = post.username,
                description = post.description,
                animalName = post.animalName,
                features = listOf(
                    Pair(R.drawable.takvimicon, post.animalAge),
                    Pair(R.drawable.catanddogicon, post.animalBreed),
                    Pair(R.drawable.noteicon, post.animalNotes)
                )
            )
        }

        // Sağdaki Aksiyon Butonları
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {

            ReelIconAction(icon = Icons.Default.Send, text = "Mesaj")
        }
    }
}

// ------------------------
// 4. STANDART POST İÇİN ÖZEL REELS LAYOUT
// ------------------------
@Composable
fun StandartPostReelLayout(post: StandartPost) {
    ReelBackground(imageUrls = post.imageUrls) { // GÜNCELLENDİ: List<String> kullanılır

        TvLogoOnly() // Varsayılan logo

        // Alt Bilgi İçeriği
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 70.dp)
        ) {
            StandartReelContent(
                profileImage = post.profileImage,
                userName = post.username,
                description = post.description
            )
        }

        // Sağdaki Aksiyon Butonları
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            ReelIconAction(icon = Icons.Default.Favorite, text = post.likeCount)
            ReelIconAction(icon = Icons.Outlined.ChatBubbleOutline, text = post.commentCount)

        }
    }
}