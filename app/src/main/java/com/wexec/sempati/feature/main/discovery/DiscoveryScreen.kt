package com.wexec.sempati.feature.main.discovery

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.wexec.sempati.R
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.feature.main.discovery.component.discovery.DiscoveryPostManager
import com.wexec.sempati.feature.main.discovery.components.CommentSheetContent
import com.wexec.sempati.feature.main.discovery.components.LikeSheetContent // 🔥 Eklendi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryScreen(
    viewModel: DiscoveryViewModel = hiltViewModel(),
    onProfileNameClick: (Int) -> Unit,
    onDmClick: (recipientId: Int, recipientName: String, recipientAvatar: String) -> Unit,
    onReelsClick: () -> Unit,
    onPetClick: (Long) -> Unit,
    onCommentProfileClick: (Int) -> Unit
) {
    val uiDataState = viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiViewModel = LocalGlobalUiViewModel.current
    val isDiscoveryLoadingBGlobal =
        globalUiViewModel.isDiscoveryLoading.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val context = LocalContext.current


    var showCommentSheet by remember { mutableStateOf(false) }
    var selectedPostIdForComment by remember { mutableStateOf<Long?>(null) }

    var showLikeSheet by remember { mutableStateOf(false) }
    var selectedPostIdForLikes by remember { mutableStateOf<Long?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isRefreshing = uiState.value is UiState.Loading &&
            uiDataState.value.postList.isNotEmpty() &&
            !uiDataState.value.isLoadingMore

    LaunchedEffect(uiDataState.value.page) {
        if (uiDataState.value.page == 1) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(isDiscoveryLoadingBGlobal.value) {
        if (isDiscoveryLoadingBGlobal.value) {
            viewModel.onIntent(DiscoveryIntent.Refresh)
            globalUiViewModel.setDiscoveryLoading(false)
        }
    }

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState.value,
        onSuccess = { },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            errorState.message?.let {
                Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
            }
        }
    )

    if (showCommentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCommentSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            val selectedPost = uiDataState.value.postList.find { it.id == selectedPostIdForComment }

            if (selectedPost != null) {
                CommentSheetContent(
                    comments = selectedPost.comments ?: emptyList(),
                    currentUserId = uiDataState.value.currentUserId?.toLong() ?: -1L,
                    onSendComment = { text ->
                        viewModel.onIntent(DiscoveryIntent.MakeComment(selectedPost.id!!, text))
                    },
                    onDeleteComment = { commentId ->
                        selectedPost.id?.let { pid ->
                            viewModel.onIntent(
                                DiscoveryIntent.DeleteComment(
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
            } else {
                Box(Modifier
                    .fillMaxWidth()
                    .height(200.dp)) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            }
        }
    }

    if (showLikeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLikeSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            val selectedPost = uiDataState.value.postList.find { it.id == selectedPostIdForLikes }

            if (selectedPost != null) {
                LikeSheetContent(
                    likes = selectedPost.likes ?: emptyList(),
                    currentUserId = uiDataState.value.currentUserId?.toLong() ?: -1L,
                    onUserClick = { userId ->
                        showLikeSheet = false // Sheet'i kapat
                        onProfileNameClick(userId.toInt()) // Profile git
                    }
                )
            } else {
                Box(Modifier
                    .fillMaxWidth()
                    .height(200.dp)) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                DiscoveryFilterRow(
                    selectedType = uiDataState.value.postType,
                    onFilterSelected = { newType ->
                        viewModel.onIntent(DiscoveryIntent.SetPostFilterType(newType))
                    }
                )
            }

            IconButton(onClick = onReelsClick) {
                Image(
                    painter = painterResource(id = R.drawable.reelsicon),
                    contentDescription = "Reels Modu",
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Box(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.onIntent(DiscoveryIntent.Refresh) },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = uiDataState.value.postList,
                        key = { _, item -> item.id ?: 0 }
                    ) { index, post ->
                        Column {
                            DiscoveryPostManager.PostCard(
                                post = post,
                                onProfileClick = { onProfileNameClick(it.toInt()) },
                                onPetClick = { onPetClick(it) },
                                onLikeClick = { id -> viewModel.onIntent(DiscoveryIntent.SetLike(id)) },
                                onCommentClick = { id ->
                                    selectedPostIdForComment = id
                                    showCommentSheet = true
                                },
                                onDmClick = { id ->
                                    onDmClick(
                                        post.user?.id?.toInt() ?: 2,
                                        post.user?.nickname ?: "",
                                        post.user?.profileIcon ?: "ICON2"
                                    )
                                },
                                onLikeCountClick = { id ->
                                    selectedPostIdForLikes = id
                                    showLikeSheet = true
                                }
                            )

                            if (index < uiDataState.value.postList.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = Color(0xFFE0E0E0)
                                )
                            }
                        }
                        if (index >= uiDataState.value.postList.lastIndex - 3 &&
                            !uiDataState.value.isLoadingMore &&
                            !uiDataState.value.isLastPage
                        ) {
                            LaunchedEffect(Unit) {
                                viewModel.onIntent(DiscoveryIntent.LoadNextPage)
                            }
                        }
                    }

                    if (uiDataState.value.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (uiDataState.value.postList.isEmpty() && uiState.value !is UiState.Loading) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.onIntent(DiscoveryIntent.Refresh) },
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Bu kategoride henüz gönderi yok.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}