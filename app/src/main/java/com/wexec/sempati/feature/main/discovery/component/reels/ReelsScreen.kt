package com.wexec.sempati.feature.main.discovery.component.reels

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.feature.main.discovery.component.FeatureItem
import com.wexec.sempati.feature.main.discovery.component.discovery.PostType
import com.wexec.sempati.feature.main.discovery.components.CommentSheetContent
import com.wexec.sempati.feature.main.postdetail.DetailMediaItem // <-- POST DETAIL'DEN IMPORT EDİLDİ

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    viewModel: ReelsViewModel = hiltViewModel(),
    onCloseClick: () -> Unit,
    onProfileClick: (Int) -> Unit,
    onDmClick: (Int, String, String?) -> Unit
) {
    val uiDataState by viewModel.uiDataState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { uiDataState.reelsList.size })
    val context = LocalContext.current

    var showCommentSheet by remember { mutableStateOf(false) }
    var selectedPostIdForComment by remember { mutableStateOf<Long?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // --- PAGINATION MANTIĞI ---
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .collect { page ->
                val totalItems = uiDataState.reelsList.size

                // Sonuna geldiysek kullanıcıya bildirebiliriz (Opsiyonel)
                if (uiDataState.isLastPage && page == totalItems - 1) {
                    Toast.makeText(context, "Tüm gönderileri gördün!", Toast.LENGTH_SHORT).show()
                }

                // Yükleme Tetikleyici
                if (totalItems > 0 &&
                    page >= totalItems - 3 &&
                    !uiDataState.isLoading &&
                    !uiDataState.isLastPage // <-- Son sayfadaysak tetikleme
                ) {
                    viewModel.onIntent(ReelsIntent.LoadNextPage)
                }
            }
    }

    // --- YORUM PENCERESİ ---
    if (showCommentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCommentSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            val selectedPost = uiDataState.reelsList.find { it.id == selectedPostIdForComment }
            if (selectedPost != null) {
                CommentSheetContent(
                    comments = selectedPost.comments ?: emptyList(),
                    currentUserId = uiDataState.currentUserId?.toLong() ?: -1L,
                    onSendComment = { text ->
                        viewModel.onIntent(ReelsIntent.MakeComment(selectedPost.id!!, text))
                    },
                    onDeleteComment = { commentId ->
                        selectedPost.id?.let { pid ->
                            viewModel.onIntent(
                                ReelsIntent.DeleteComment(
                                    pid.toInt(),
                                    commentId.toInt()
                                )
                            )
                        }
                    }
                )
            }
        }
    }

    // --- ANA EKRAN ---
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {

            if (uiDataState.reelsList.isEmpty() && uiDataState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            } else {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 0
                ) { page ->
                    val post = uiDataState.reelsList.getOrNull(page)

                    if (post != null) {
                        // Oynatma koşulu: Aktif sayfa ve scroll durmuşsa
                        val shouldPlay =
                            (pagerState.currentPage == page) && !pagerState.isScrollInProgress

                        ReelsItem(
                            post = post,
                            shouldPlay = shouldPlay,
                            onLikeClick = {
                                post.id?.let {
                                    viewModel.onIntent(
                                        ReelsIntent.LikePost(
                                            it
                                        )
                                    )
                                }
                            },
                            onCommentClick = {
                                post.id?.let {
                                    selectedPostIdForComment = it
                                    showCommentSheet = true
                                }
                            },
                            onProfileClick = { post.user?.id?.let { onProfileClick(it.toInt()) } },
                            onDmClick = {
                                onDmClick(
                                    post.user?.id?.toInt() ?: 0,
                                    post.user?.nickname ?: "Anonim",
                                    post.user?.profileIcon
                                )
                            }
                        )
                    }
                }
            }

            // Kapat Butonu
            IconButton(
                onClick = onCloseClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Kapat",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}


@Composable
fun ReelsItem(
    post: PostItem,
    shouldPlay: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onProfileClick: () -> Unit,
    onDmClick: () -> Unit
) {
    val mediaUrls = post.mediaUrls ?: emptyList()

    // Yatay kaydırma için Pager Sta
    val horizontalPagerState = rememberPagerState(pageCount = { mediaUrls.size })

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)) {

        // 1. MEDYA (HorizontalPager ile çoklu medya desteği)
        if (mediaUrls.isNotEmpty()) {
            HorizontalPager(
                state = horizontalPagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val url = mediaUrls[page]
                val isVideo = url.lowercase().let {
                    it.endsWith(".mp4") || it.contains("video") || it.endsWith(".m3u8")
                }

                // Oynatma Koşulu:
                // 1. Dikey Pager aktif sayfada olmalı (shouldPlay)
                // 2. Yatay Pager aktif resimde olmalı (currentPage == page)
                val isCurrentMediaVisible = shouldPlay && (horizontalPagerState.currentPage == page)

                DetailMediaItem(
                    url = url,
                    isVideo = isVideo,
                    shouldAutoPlay = isCurrentMediaVisible
                )
            }
        } else {
            // Medya yoksa placeholder (Opsiyonel)
            Box(modifier = Modifier
                .fillMaxSize()
                .background(Color.DarkGray))
        }

        // 2. SAYFA GÖSTERGESİ (Noktalar - Eğer birden fazla medya varsa)
        if (mediaUrls.size > 1) {
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 80.dp), // Üstteki butonların altına gelmesi için
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(mediaUrls.size) { iteration ->
                    val color = if (horizontalPagerState.currentPage == iteration)
                        Color.White else Color.Gray.copy(alpha = 0.5f)

                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(6.dp)
                    )
                }
            }
        }

        // 3. GÖLGE (Yazıların okunması için)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
        )

        // 4. SAĞ BUTONLAR (Değişmedi)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 100.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Like
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Beğen",
                    tint = if (post.isLiked) Color.Red else Color.White,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onLikeClick() }
                )
                Text(
                    text = "${post.likeCount ?: 0}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Comment
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Yorum",
                    tint = Color.White,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { onCommentClick() }
                )
                Text(
                    text = "${post.comments?.size ?: 0}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // DM
            Icon(
                imageVector = Icons.Outlined.Send,
                contentDescription = "Mesaj",
                tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onDmClick() }
            )
        }

        // 5. SOL ALT BİLGİLER (Değişmedi)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 40.dp, start = 16.dp, end = 80.dp)
        ) {
            // Profil
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onProfileClick() }
            ) {
                val iconSelector: Int = UserIcon.entries
                    .find { it.displayName == post.user?.profileIcon }
                    ?.iconResId ?: R.drawable.anonim

                Image(
                    painter = painterResource(id = iconSelector),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = post.user?.nickname ?: "Anonim",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Açıklama
            if (!post.description.isNullOrEmpty()) {
                Text(
                    text = post.description!!,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Etiketler
            val selectedType =
                PostType.entries.find { it.name.equals(post.type, ignoreCase = true) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (selectedType) {
                    PostType.LOST -> FeatureItem(
                        R.drawable.ic_launcher_background,
                        "KAYIP",
                        Color.White,
                        Color.White
                    )

                    PostType.ADOPTION -> FeatureItem(
                        R.drawable.catanddogicon,
                        "SAHİPLEN",
                        Color.White,
                        Color.White
                    )

                    PostType.CARETAKER -> FeatureItem(
                        R.drawable.noteicon,
                        "BAKICI",
                        Color.White,
                        Color.White
                    )

                    else -> {}
                }
            }
        }
    }
}