package com.wexec.sempati.feature.main.discovery

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.main.discovery.component.data.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiscoveryViewModel @Inject constructor(
    private val discoveryRepository: DiscoveryRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<DiscoveryDataState, DiscoveryIntent>(DiscoveryDataState()) {

    private val PAGE_SIZE = 15

    init {
        // ViewModel başladığında ID'yi al ve state'e kaydet
        viewModelScope.launch {
            val myUserId = dataStoreManager.getUserId.firstOrNull()
            updateState { copy(currentUserId = myUserId) }
            // ID alındıktan sonra postları çekmek daha güvenli olabilir ama paralel de olabilir.
            getPosts(isFirstLoad = true, newFilter = uiDataState.value.postType)
        }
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

            is DiscoveryIntent.SetLike -> {
                likePost(intent.postId)
            }

            is DiscoveryIntent.MakeComment -> {
                makeComment(intent.postId, intent.comment)
            }

            is DiscoveryIntent.DeleteComment -> {
                deleteComment(intent.postId, intent.commentId)
            }
        }
    }

    private fun deleteComment(postId: Int, commentId: Int) {
        viewModelScope.launch {
            // İsteğe bağlı: UI'da loading göstermek istersen
            // updateUiState(UiState.Loading)

            // Yorum silme isteği
            val response = discoveryRepository.deleteComment(commentId)

            when (response) {
                is BaseResponse.Success -> {
                    // Listeyi güncelleme mantığı
                    val currentList = uiDataState.value.postList.toMutableList()
                    val index = currentList.indexOfFirst { it.id?.toInt() == postId }

                    if (index != -1) {
                        val post = currentList[index]

                        // Yorum listesinden silinen yorumu filtrele
                        val updatedComments = post.comments?.filter { it.id?.toInt() != commentId }

                        // Postu güncelle (yorum sayısı otomatik azalmış olacak)
                        currentList[index] = post.copy(comments = updatedComments)

                        updateState {
                            // .toList() ile yeni referans
                            copy(postList = currentList.toList())
                        }
                    }
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        }
    }

    private fun makeComment(postId: Long, text: String) {
        viewModelScope.launch {
            val response = discoveryRepository.makeComment(postId.toInt(), text)

            when (response) {
                is BaseResponse.Success -> {
                    val newComment = response.data

                    val currentList = uiDataState.value.postList.toMutableList()
                    val index = currentList.indexOfFirst { it.id == postId }

                    if (index != -1) {
                        val post = currentList[index]
                        val updatedComments = ArrayList(post.comments ?: emptyList())
                        updatedComments.add(newComment)

                        currentList[index] = post.copy(comments = updatedComments)

                        updateState {
                            copy(postList = currentList.toList())
                        }
                    }
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        }
    }

    private fun likePost(postId: Long) {
        val currentList = uiDataState.value.postList.toMutableList()
        val index = currentList.indexOfFirst { it.id == postId }

        if (index != -1) {
            val post = currentList[index]

            val newIsLiked = !post.isLiked
            val currentCount = post.likeCount ?: 0
            val newLikeCount = if (newIsLiked) currentCount + 1 else maxOf(0, currentCount - 1)

            currentList[index] = post.copy(
                isLiked = newIsLiked,
                likeCount = newLikeCount
            )

            updateState {
                copy(postList = currentList.toList())
            }

            viewModelScope.launch {
                try {
                    discoveryRepository.toggleLike(postId.toInt())
                } catch (e: Exception) {
                    Log.e("DiscoveryViewModel", "Like error: ${e.message}")
                }
            }
        }
    }

    private fun getPosts(isFirstLoad: Boolean, newFilter: Post.PostType?) {
        viewModelScope.launch {
            // State'den ID'yi al (init bloğunda zaten set edilmişti) veya tekrar çek
            val myUserIdStr = uiDataState.value.currentUserId?.toString()
                ?: dataStoreManager.getUserId.firstOrNull()?.toString()

            Log.d("LIKE_DEBUG", "Benim ID: $myUserIdStr")

            val currentPage = if (isFirstLoad) 0 else uiDataState.value.page

            val currentSeed = if (isFirstLoad) {
                (0..1000).random().toString()
            } else {
                uiDataState.value.seed ?: (0..1000).random().toString()
            }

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
                seed = currentSeed
            )

            when (response) {
                is BaseResponse.Error -> {
                    updateState { copy(isLoadingMore = false) }
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    val payload = response.data
                    val rawItems = payload.content ?: emptyList()

                    val processedItems = rawItems.map { post ->
                        val amILiked = if (myUserIdStr != null && myUserIdStr != "null") {
                            post.likes?.any { likeDto ->
                                val likerId = likeDto.user?.id?.toString()
                                likerId == myUserIdStr
                            } ?: false
                        } else {
                            false
                        }
                        post.copy(isLiked = amILiked)
                    }

                    val isLast = payload.last ?: true
                    val currentPosts = if (isFirstLoad) emptyList() else uiDataState.value.postList

                    val updatedPostList = (currentPosts + processedItems).distinctBy { it.id }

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