package com.wexec.sempati.feature.main.discovery

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.feature.main.component.data.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class DiscoveryViewModel @Inject constructor(
    private val discoveryRepository: DiscoveryRepository
) : CoreViewModel<DiscoveryDataState, DiscoveryIntent>(DiscoveryDataState()) {

    private val PAGE_SIZE = 5

    init {
        getPosts(isFirstLoad = true, newFilter = uiDataState.value.postType)
    }

    override suspend fun handleIntent(intent: DiscoveryIntent) {
        when (intent) {
            is DiscoveryIntent.SetPostFilterType -> {
                updateState { copy(postType = intent.postType) }
                getPosts(isFirstLoad = true, newFilter = intent.postType)
            }

            is DiscoveryIntent.LoadNextPage -> {
                if (uiDataState.value.isLastPage || uiDataState.value.isLoadingMore) return
                getPosts(isFirstLoad = false, newFilter = uiDataState.value.postType)
            }

            is DiscoveryIntent.Refresh -> {
                getPosts(isFirstLoad = true, newFilter = uiDataState.value.postType)
            }
        }
    }

    private fun getPosts(isFirstLoad: Boolean, newFilter: Post.PostType?) {
        viewModelScope.launch {
            val currentPage = if (isFirstLoad) 0 else uiDataState.value.page

            val currentSeed = if (isFirstLoad) {
                (0..1000).random().toString()
            } else {
                uiDataState.value.seed ?: (0..1000).random().toString()
            }

            Log.d("DiscoveryViewModel", "Kullanılan Seed: $currentSeed - Sayfa: $currentPage")

            if (isFirstLoad) {
                updateUiState(UiState.Loading)
                updateState { copy(page = 0, postList = emptyList(), seed = currentSeed) }
            } else {
                updateState { copy(isLoadingMore = true) }
            }

            val response = discoveryRepository.getAllPost(
                page = currentPage,
                size = PAGE_SIZE,
                type = newFilter?.type,
                seed = currentSeed // <--- Sabitlenen seed'i gönder
            )

            when (response) {
                is BaseResponse.Error -> {
                    updateState { copy(isLoadingMore = false) }
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    val payload = response.data
                    val newItems = payload.content ?: emptyList()
                    val isLast = payload.last ?: true

                    val currentPosts = if (isFirstLoad) emptyList() else uiDataState.value.postList
                    val updatedPostList = currentPosts + newItems

                    updateState {
                        copy(
                            postList = updatedPostList,
                            page = currentPage + 1,
                            isLastPage = isLast,
                            isLoadingMore = false
                        )
                    }
                    updateUiState(UiState.Success(updatedPostList, "Success"))
                }
            }
        }
    }
}