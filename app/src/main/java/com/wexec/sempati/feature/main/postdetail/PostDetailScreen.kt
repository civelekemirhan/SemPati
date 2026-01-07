package com.wexec.sempati.feature.main.postdetail

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wexec.sempati.R
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.core.common_ui.VideoPlayer
import com.wexec.sempati.feature.main.discovery.components.CommentSheetContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: Int?,
    onBackClick: () -> Unit,
    viewModel: PostDetailViewModel = hiltViewModel()
) {
    val uiDataState by viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val globalUiViewModel = LocalGlobalUiViewModel.current

    var showOptionsSheet by remember { mutableStateOf(false) }
    var showCommentSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val optionsSheetState = rememberModalBottomSheetState()
    val commentSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(postId) {
        postId?.let { viewModel.onIntent(PostDetailIntent.LoadPostDetail(it)) }
    }

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState,
        onSuccess = { success ->
            if ((success as? UiState.Success<*>)?.message == "BACK") {
                Toast.makeText(context, "Gönderi silindi.", Toast.LENGTH_SHORT).show()
                globalUiViewModel.setProfileLoading(true)
                globalUiViewModel.setDiscoveryLoading(true)
                onBackClick()
            }
        },
        onError = { error -> }
    )

    if (showCommentSheet && uiDataState.postItem != null) {
        ModalBottomSheet(
            onDismissRequest = { showCommentSheet = false },
            sheetState = commentSheetState,
            containerColor = Color.White,
        ) {
            CommentSheetContent(
                comments = uiDataState.postItem!!.comments ?: emptyList(),
                currentUserId = uiDataState.currentUserId?.toLong() ?: -1L,
                onSendComment = { text ->
                    uiDataState.postItem?.id?.let { pid ->
                        viewModel.onIntent(PostDetailIntent.MakeComment(pid.toInt(), text))
                    }
                },
                onDeleteComment = { commentId ->
                    // viewModel.onIntent(PostDetailIntent.DeleteComment(commentId))
                }
            )
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("GÖNDERİ", fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    uiDataState.postItem?.user?.id?.let { ownerId ->
                        if (uiDataState.currentUserId == ownerId.toInt()) {
                            IconButton(onClick = { showOptionsSheet = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Seçenekler")
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            if (uiState is UiState.Loading && uiDataState.postItem == null) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    strokeWidth = 2.dp,
                    color = Color.Black
                )
            } else {
                PullToRefreshBox(
                    isRefreshing = uiState is UiState.Loading && uiDataState.postItem != null,
                    onRefresh = { postId?.let { viewModel.onIntent(PostDetailIntent.LoadPostDetail(it)) } },
                    modifier = Modifier.fillMaxSize()
                ) {
                    uiDataState.postItem?.let { post ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            // --- USER INFO ---
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF2F2F2))
                                        .border(
                                            0.5.dp,
                                            Color.LightGray.copy(alpha = 0.4f),
                                            CircleShape
                                        )
                                ) {
                                    val iconSelector = UserIcon.entries
                                        .find { it.displayName == post.user?.profileIcon }
                                        ?.iconResId ?: R.drawable.anonim
                                    Image(
                                        painter = painterResource(iconSelector),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = post.user?.nickname ?: "kullanici",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    if (!post.address.isNullOrEmpty()) {
                                        Text(text = post.address!!, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }

                            // --- MEDIA PAGER (VIDEO DESTEKLİ) ---
                            if (!post.mediaUrls.isNullOrEmpty()) {
                                val pagerState =
                                    rememberPagerState(pageCount = { post.mediaUrls!!.size })
                                val isSettled = !pagerState.isScrollInProgress

                                // DÜZELTME 1: Box'a clipToBounds ekledik
                                Box(modifier = Modifier.clipToBounds()) {
                                    HorizontalPager(
                                        state = pagerState,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f) // Kare Görünüm
                                            .background(Color.Black) // Arka plan siyah (Video için)
                                    ) { page ->
                                        val mediaUrl = post.mediaUrls!![page]
                                        val isVideo = mediaUrl.lowercase().endsWith(".mp4") ||
                                                mediaUrl.lowercase().endsWith(".mov") ||
                                                mediaUrl.lowercase().contains("video")

                                        // Sadece o anki sayfa ise ve scroll durduysa oynat
                                        val shouldPlay =
                                            (pagerState.currentPage == page) && isSettled

                                        DetailMediaItem(
                                            url = mediaUrl,
                                            isVideo = isVideo,
                                            shouldAutoPlay = shouldPlay
                                        )
                                    }

                                    // Sayfa Göstergesi
                                    if (post.mediaUrls!!.size > 1) {
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 12.dp)
                                                .background(
                                                    Color.Black.copy(alpha = 0.3f),
                                                    CircleShape
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            repeat(post.mediaUrls!!.size) { iteration ->
                                                val color = if (pagerState.currentPage == iteration)
                                                    Color.White else Color.White.copy(alpha = 0.5f)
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
                                }
                            }

                            // --- ACTIONS ---
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val heartIcon =
                                    if (post.isLiked) R.drawable.reshot_icon_heart_nz4p6xs2bv else R.drawable.heart_thin_icon
                                val heartTint = if (post.isLiked) Color.Red else Color.Black

                                IconButton(onClick = {
                                    post.id?.let { viewModel.onIntent(PostDetailIntent.SetLike(it.toInt())) }
                                }) {
                                    Icon(
                                        painter = painterResource(id = heartIcon),
                                        contentDescription = "Beğen",
                                        tint = heartTint,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = (post.likeCount ?: 0).toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.width(16.dp))

                                IconButton(onClick = { showCommentSheet = true }) {
                                    Icon(
                                        Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = "Yorum",
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = (post.comments?.size ?: 0).toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.weight(1f))
                            }

                            // --- DETAILS ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 15.dp)
                            ) {
                                if ((post.likeCount ?: 0) > 0) {
                                    Text(
                                        text = "${post.likeCount} beğenme",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }

                                if (!post.description.isNullOrEmpty()) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                                append(post.user?.nickname ?: "kullanici")
                                            }
                                            append(" ")
                                            append(post.description!!)
                                        },
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp
                                    )
                                }

                                if ((post.comments?.size ?: 0) > 0) {
                                    Text(
                                        text = "${post.comments?.size} yorumun tümünü gör",
                                        color = Color.Gray,
                                        fontSize = 13.sp,
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .clickable { showCommentSheet = true }
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = post.createdAt?.take(10) ?: "",
                                    fontSize = 10.sp,
                                    color = Color.LightGray,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(50.dp))
                        }
                    }
                }
            }
        }
    }

    if (showOptionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showOptionsSheet = false },
            sheetState = optionsSheetState,
            containerColor = Color.White,
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.LightGray) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, top = 8.dp)
            ) {
                ListItem(
                    headlineContent = { Text("Gönderiyi Sil", color = Color.Red, fontWeight = FontWeight.Medium) },
                    leadingContent = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) },
                    modifier = Modifier.clickable {
                        showOptionsSheet = false
                        showDeleteDialog = true
                    }
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Gönderiyi Sil") },
            text = { Text("Bu gönderiyi silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        uiDataState.postItem?.id?.let { pid ->
                            viewModel.onIntent(PostDetailIntent.DeletePost(pid.toInt()))
                        }
                    }
                ) {
                    Text("Sil", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Vazgeç", color = Color.Black)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun DetailMediaItem(
    url: String,
    isVideo: Boolean,
    shouldAutoPlay: Boolean
) {
    var isUserPaused by remember { mutableStateOf(false) }

    // Kullanıcıya oynatılıyor mu?
    val isPlaying = shouldAutoPlay && !isUserPaused

    Card(
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (isVideo) isUserPaused = !isUserPaused
            }
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

            // 1. KATMAN: KAPAK RESMİ (THUMBNAIL)
            // Video oynasa bile altta bu resim durur, böylece yüklenirken siyah ekran görünmez.
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url) // Coil videodan otomatik resim alır
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 2. KATMAN: VIDEO PLAYER
            if (isVideo && shouldAutoPlay) {
                // Sadece ve sadece oynatma sırası bendeyse Player'ı sahneye çağır
                VideoPlayer(
                    uri = Uri.parse(url),
                    shouldPlay = !isUserPaused,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 3. KATMAN: İKONLAR
            if (isVideo) {
                if (isUserPaused) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Oynat",
                        tint = Color.White.copy(0.8f),
                        modifier = Modifier.size(64.dp)
                    )
                } else if (!shouldAutoPlay) {
                    // Video olduğunu belli eden küçük ikon (Liste kayarken görünür)
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = null,
                        tint = Color.White.copy(0.8f),
                        modifier = Modifier
                            .size(32.dp)
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}