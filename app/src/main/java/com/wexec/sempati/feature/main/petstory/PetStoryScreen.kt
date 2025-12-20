package com.wexec.sempati.feature.main.petstory

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PetStoryScreen(
    petId: Int,
    onCloseClick: () -> Unit,
    viewModel: PetStoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(petId) {
        viewModel.onIntent(PetStoryIntent.LoadPetStories(petId))
    }

    // 1. UiStateHandler: Sadece Yan Etkileri (Toast, Global Loading) yönetir
    // Burada Composable çizimi YAPILMAZ.
    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState,
        onSuccess = {
            // Başarılı olduğunda özel bir toast veya navigasyon gerekmiyorsa boş bırakabilirsin.
            // UI çizimi aşağıda state durumuna göre yapılacak.
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            Toast.makeText(context, errorState.message.toString(), Toast.LENGTH_LONG).show()
            Log.e("PetStoryScreen", "Hata: ${errorState.message}")
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Hata Durumu (Ekran ortasında mesaj göstermek istersen)
        if (uiState is UiState.Error<*>) {
            ErrorStateDisplay(
                message = "Hata",
                onCloseClick = onCloseClick
            )
        }
        // Veri Yüklendi ve Resim Listesi Dolu
        else if (state.imageUrls.isNotEmpty()) {
            StoryContent(
                imageUrls = state.imageUrls,
                petName = state.petName,
                onCloseClick = onCloseClick
            )
        }
        // Veri Yüklendi (Success) ama Liste Boş
        else if (uiState is UiState.Success<*> && state.imageUrls.isEmpty()) {
            EmptyStateDisplay(onCloseClick = onCloseClick)
        }

        // Not: Loading durumu UiStateHandler içindeki Global Loading ile yönetiliyorsa
        // buraya ekstradan CircularProgressIndicator koymana gerek yok.
        // Ama siyah ekranda global loading yerine lokal loading istersen buraya ekleyebilirsin.
    }
}

// ... Diğer Composable fonksiyonların (StoryContent, StoryImageItem vb.) aynen kalacak ...
// Aşağısı senin kodlarınla aynı, tekrar kopyalamana gerek yok, sadece yukarıdaki yapıyı değiştirmen yeterli.

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StoryContent(
    imageUrls: List<String>,
    petName: String,
    onCloseClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { imageUrls.size })

    // DÜZELTME: Her şeyi kapsayan bir Box ekledik.
    // Böylece içindeki elemanlar (Resim ve Kontroller) üst üste binebilir
    // ve .align() fonksiyonu çalışır.
    Box(modifier = Modifier.fillMaxSize()) {

        // 1. Katman: Resimler (En altta)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            StoryImageItem(imageUrl = imageUrls[page])
        }

        // 2. Katman: Üst Kontroller (Progress Bar, İsim, Kapatma)
        // Box içinde olduğu için artık .align() kullanabiliriz.
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter) // <--- ARTIK HATA VERMEZ
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(top = 8.dp, start = 12.dp, end = 12.dp, bottom = 16.dp)
        ) {

            StoryProgressIndicator(
                totalCount = imageUrls.size,
                currentIndex = pagerState.currentPage
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Başlık Alanı (Pet ismi ve Kapat butonu)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Sol taraf: Pet İsmi
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (petName.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = petName,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                // Sağ taraf: Kapatma butonu
                IconButton(onClick = onCloseClick) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Kapat",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

// ... StoryImageItem, StoryProgressIndicator, EmptyStateDisplay, ErrorStateDisplay ve StoryCloseButton aynı kalacak ...
@Composable
fun StoryImageItem(imageUrl: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = "Story Image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun StoryProgressIndicator(totalCount: Int, currentIndex: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(totalCount) { index ->
            val color = if (index <= currentIndex) Color.White else Color.White.copy(alpha = 0.3f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun StoryCloseButton(onCloseClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onCloseClick,
        modifier = modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Kapat",
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun EmptyStateDisplay(onCloseClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Pets,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Bu dostumuzun henüz hiç hikayesi yok.",
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        StoryCloseButton(
            onCloseClick = onCloseClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
        )
    }
}

@Composable
fun ErrorStateDisplay(message: String, onCloseClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Bir sorun oluştu",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
        StoryCloseButton(
            onCloseClick = onCloseClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
        )
    }
}