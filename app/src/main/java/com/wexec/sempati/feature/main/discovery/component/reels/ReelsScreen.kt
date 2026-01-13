package com.wexec.sempati.feature.main.discovery.component.reels

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.feature.main.discovery.component.discovery.PostType
import com.wexec.sempati.feature.main.discovery.components.CommentSheetContent
import com.wexec.sempati.feature.main.discovery.components.LikeSheetContent
import com.wexec.sempati.feature.main.postdetail.DetailMediaItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    viewModel: ReelsViewModel = hiltViewModel(),
    onCloseClick: () -> Unit,
    onProfileClick: (Int) -> Unit,
    onDmClick: (Int, String, String?) -> Unit,
    onPetClick: (Long) -> Unit,
    onCommentProfileClick: (Int) -> Unit
) {
    val uiDataState by viewModel.uiDataState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { uiDataState.reelsList.size })
    val context = LocalContext.current

    var showCommentSheet by remember { mutableStateOf(false) }
    var selectedPostIdForComment by remember { mutableStateOf<Long?>(null) }

    var showLikeSheet by remember { mutableStateOf(false) }
    var selectedPostIdForLikes by remember { mutableStateOf<Long?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val likeSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .collect { page ->
                val totalItems = uiDataState.reelsList.size
                if (uiDataState.isLastPage && page == totalItems - 1) {
                    Toast.makeText(context, "Tüm gönderileri gördün!", Toast.LENGTH_SHORT).show()
                }
                if (totalItems > 0 && page >= totalItems - 3 && !uiDataState.isLoading && !uiDataState.isLastPage) {
                    viewModel.onIntent(ReelsIntent.LoadNextPage)
                }
            }
    }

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
                    },
                    onClickComment = {
                        if (it != null) {
                            onCommentProfileClick(it.toInt())
                        }
                    }
                )
            }
        }
    }

    if (showLikeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLikeSheet = false },
            sheetState = likeSheetState,
            containerColor = Color.White,
        ) {
            val selectedPost = uiDataState.reelsList.find { it.id == selectedPostIdForLikes }
            if (selectedPost != null) {
                LikeSheetContent(
                    likes = selectedPost.likes ?: emptyList(),
                    currentUserId = uiDataState.currentUserId?.toLong() ?: -1L,
                    onUserClick = { userId ->
                        showLikeSheet = false
                        onCommentProfileClick(userId.toInt())
                    }
                )
            }
        }
    }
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
                                    selectedPostIdForComment = it; showCommentSheet = true
                                }
                            },
                            onProfileClick = { post.user?.id?.let { onProfileClick(it.toInt()) } },
                            onDmClick = {
                                onDmClick(
                                    post.user?.id?.toInt() ?: 0,
                                    post.user?.nickname ?: "Anonim",
                                    post.user?.profileIcon
                                )
                            },
                            onPetClick = onPetClick,
                            onLikeCountClick = {
                                post.id?.let {
                                    selectedPostIdForLikes = it
                                    showLikeSheet = true
                                }
                            }
                        )
                    }
                }
            }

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
    onDmClick: () -> Unit,
    onPetClick: (Long) -> Unit,
    onLikeCountClick: () -> Unit
) {
    val mediaUrls = post.mediaUrls ?: emptyList()
    val horizontalPagerState = rememberPagerState(pageCount = { mediaUrls.size })
    val taggedPets = post.taggedPets ?: emptyList()

    var showHeartAnim by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)

    ) {
        if (mediaUrls.isNotEmpty()) {
            HorizontalPager(
                state = horizontalPagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val url = mediaUrls[page]
                val isVideo = url.lowercase()
                    .let { it.endsWith(".mp4") || it.contains("video") || it.endsWith(".m3u8") }
                val isCurrentMediaVisible = shouldPlay && (horizontalPagerState.currentPage == page)

                DetailMediaItem(
                    url = url,
                    isVideo = isVideo,
                    shouldAutoPlay = isCurrentMediaVisible,
                    onDoubleTap = {
                        if (!post.isLiked) {
                            onLikeClick()
                        }
                        showHeartAnim = true
                    }
                )
            }
        } else {
            Box(modifier = Modifier
                .fillMaxSize()
                .background(Color.DarkGray))
        }

        if (showHeartAnim) {
            ReelsHeartAnimation(
                onAnimFinished = { showHeartAnim = false }
            )
        }

        if (mediaUrls.size > 1) {
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(mediaUrls.size) { iteration ->
                    val color =
                        if (horizontalPagerState.currentPage == iteration) Color.White else Color.Gray.copy(
                            alpha = 0.5f
                        )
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.9f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 100.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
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
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onLikeCountClick() }
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Yorum",
                    tint = Color.White,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { onCommentClick() })
                Text(
                    text = "${post.comments?.size ?: 0}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = Icons.Outlined.Send,
                contentDescription = "Mesaj",
                tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onDmClick() })
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 30.dp, start = 16.dp, end = 80.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onProfileClick() }
            ) {
                val iconSelector: Int =
                    UserIcon.entries.find { it.displayName == post.user?.profileIcon }?.iconResId
                        ?: R.drawable.anonim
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

            if (!post.description.isNullOrEmpty()) {
                Text(
                    text = post.description!!,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3
                )
            }

            if (taggedPets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(taggedPets) { pet ->
                        ReelsPetChip(pet = pet, onClick = { pet.id?.let { onPetClick(it) } })
                    }
                }
            }


            val selectedType =
                PostType.entries.find { it.name.equals(post.type, ignoreCase = true) }
            val (badgeText, badgeColor) = when (selectedType) {
                PostType.LOST -> "KAYIP" to Color(0xFFD32F2F)
                PostType.ADOPTION -> "YUVA ARIYOR" to Color(0xFF00B894)
                PostType.CARETAKER -> "BAKICI ARANIYOR" to Color(0xFFFFA502)
                else -> null to Color.Transparent
            }

            if (badgeText != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .background(badgeColor.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ReelsHeartAnimation(onAnimFinished: () -> Unit) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.2f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        delay(300)
        launch { scale.animateTo(0f) }
        launch { alpha.animateTo(0f) }
        onAnimFinished()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = Color.White.copy(alpha = alpha.value),
            modifier = Modifier
                .size(100.dp)
                .scale(scale.value)
        )
    }
}

@Composable
fun ReelsPetChip(pet: PetDto, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.5f))
            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Pets,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "${pet.name} • ${pet.breed}",
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}