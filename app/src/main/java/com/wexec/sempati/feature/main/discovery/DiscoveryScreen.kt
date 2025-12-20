package com.wexec.sempati.feature.main.discovery

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.feature.main.component.discovery.DiscoveryPostManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryScreen(
    viewModel: DiscoveryViewModel = hiltViewModel(),
    onProfileNameClick: (Int) -> Unit,
) {
    val uiDataState = viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val context = LocalContext.current

    val isRefreshing = uiState.value is UiState.Loading &&
            uiDataState.value.postList.isNotEmpty() &&
            !uiDataState.value.isLoadingMore


    LaunchedEffect(uiDataState.value.page) {
        if (uiDataState.value.page == 1) {  // İlk sayfa yüklenince
            listState.scrollToItem(0)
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

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        DiscoveryFilterRow(
            selectedType = uiDataState.value.postType,
            onFilterSelected = { newType ->
                viewModel.onIntent(DiscoveryIntent.SetPostFilterType(newType))
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (uiState.value is UiState.Loading && uiDataState.value.postList.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.onIntent(DiscoveryIntent.Refresh) },
                    modifier = Modifier.fillMaxSize()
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
                            DiscoveryPostManager.PostCard(
                                post = post,
                                onProfileClick = {
                                    onProfileNameClick(it.toInt())
                                },
                                onLikeClick = { id -> Log.d("LikeClick", "Post ID: $id") },
                                onCommentClick = { id -> },
                                onDmClick = { id -> }
                            )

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
            }

            if (uiDataState.value.postList.isEmpty() && uiState.value !is UiState.Loading) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.onIntent(DiscoveryIntent.Refresh) },
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Bu kategoride henüz gönderi yok.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}