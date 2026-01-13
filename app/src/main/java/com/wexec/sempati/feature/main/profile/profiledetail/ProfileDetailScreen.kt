package com.wexec.sempati.feature.main.profile.profiledetail

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.feature.main.profile.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(
    userId: Int,
    onPostClick: (Long?) -> Unit,
    onPetClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToChat: (
        recipientName: String,
        recipientIcon: String
    ) -> Unit,
    viewModel: ProfileDetailViewModel = hiltViewModel()
) {
    val uiDataState = viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(userId) {
        viewModel.onIntent(ProfileDetailIntent.Refresh(userId))
    }

    val scrollState = rememberLazyGridState()

    val isCollapsed by remember {
        derivedStateOf {
            scrollState.firstVisibleItemIndex > 0 || scrollState.firstVisibleItemScrollOffset > 300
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

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AnimatedTopBar(
                isCollapsed = isCollapsed,
                userName = uiDataState.value.userName,
                userAvatar = uiDataState.value.userAvatar,
                onBackClick = onBackClick,
                onLogoutClick = null,
                onAddPetClick = null,
                onQrClick = null,
                onChatClick = {
                    onNavigateToChat(
                        uiDataState.value.userName,
                        uiDataState.value.userAvatar
                    )
                },
                modifier = Modifier.statusBarsPadding()
            )
        }
    ) { innerPadding ->

        if (uiState.value is UiState.Loading && uiDataState.value.userName.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00B894))
            }
        } else {
            PullToRefreshBox(
                isRefreshing = uiState.value is UiState.Loading,
                onRefresh = { viewModel.onIntent(ProfileDetailIntent.Refresh(userId)) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyVerticalGrid(
                    state = scrollState,
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    item(span = { GridItemSpan(3) }) {
                        val iconSelector = UserIcon.entries
                            .find { it.displayName == uiDataState.value.userAvatar }
                            ?.iconResId ?: R.drawable.anonim

                        ProfileHeaderExpanded(
                            avatarUrl = iconSelector,
                            name = uiDataState.value.userName,
                            bio = uiDataState.value.userBio,
                            postCount = uiDataState.value.userPosts?.size ?: 0,
                            petCount = uiDataState.value.userPets?.size ?: 0,
                            onEditClick = null
                        )
                    }

                    if (!uiDataState.value.userPets.isNullOrEmpty()) {
                        item(span = { GridItemSpan(3) }) {
                            Column {
                                PaddingTitle(text = "Evcil Hayvanları")
                                PetsLazyRow(
                                    pets = uiDataState.value.userPets!!,
                                    onPetClick = onPetClick
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }
                    }

                    item(span = { GridItemSpan(3) }) {
                        PaddingTitle(text = "Gönderiler")
                    }

                    if (!uiDataState.value.userPosts.isNullOrEmpty()) {
                        items(uiDataState.value.userPosts!!) { post ->
                            PostGridItem(post, onPostClick)
                        }
                    } else {
                        item(span = { GridItemSpan(3) }) {
                            EmptyPostsState()
                        }
                    }
                }
            }
        }
    }
}