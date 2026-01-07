package com.wexec.sempati.feature.main.postdetail

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
// Repository'ye erişim için DiscoveryRepository'yi buraya inject etmemiz gerekebilir
// veya PostDetailRepository içinde de bu fonksiyonlar olmalı.
// Şimdilik DiscoveryRepository'yi buraya ekliyorum çünkü like/comment orada.
import com.wexec.sempati.feature.main.discovery.DiscoveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    private val postDetailRepository: PostDetailRepository,
    private val discoveryRepository: DiscoveryRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<PostDetailDataState, PostDetailIntent>(PostDetailDataState()) {

    init {
        viewModelScope.launch {
            val currentUserId = dataStoreManager.getUserId.firstOrNull()
            updateState {
                copy(currentUserId = currentUserId)
            }
        }
    }

    override suspend fun handleIntent(intent: PostDetailIntent) {
        when (intent) {
            is PostDetailIntent.LoadPostDetail -> getPostDetail(intent.postId)
            is PostDetailIntent.SetLike -> likePost(intent.postId)
            is PostDetailIntent.MakeComment -> makeComment(intent.postId, intent.comment)
            is PostDetailIntent.DeletePost -> deletePost(intent.postId)
        }
    }

    private fun deletePost(postId: Int) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = postDetailRepository.deletePost(postId)
            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    updateUiState(UiState.Success(response.data, "BACK"))
                }
            }
        }
    }

    private fun likePost(postId: Int) {
        val currentPost = uiDataState.value.postItem ?: return

        val newIsLiked = !currentPost.isLiked
        val currentCount = currentPost.likeCount ?: 0
        val newLikeCount = if (newIsLiked) currentCount + 1 else maxOf(0, currentCount - 1)

        val updatedPost = currentPost.copy(
            isLiked = newIsLiked,
            likeCount = newLikeCount
        )

        updateState { copy(postItem = updatedPost) }

        viewModelScope.launch {
            try {
                discoveryRepository.toggleLike(postId)
            } catch (e: Exception) {
                Log.e("PostDetailVM", "Like error: ${e.message}")
            }
        }
    }

    private fun makeComment(postId: Int, text: String) {
        viewModelScope.launch {
            val response = discoveryRepository.makeComment(postId, text)

            when (response) {
                is BaseResponse.Success -> {
                    val newComment = response.data
                    val currentPost = uiDataState.value.postItem ?: return@launch

                    val updatedComments = ArrayList(currentPost.comments ?: emptyList())
                    updatedComments.add(newComment)

                    val updatedPost = currentPost.copy(comments = updatedComments)

                    updateState { copy(postItem = updatedPost) }
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        }
    }

    private fun getPostDetail(postId: Int) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val myUserIdStr = dataStoreManager.getUserId.firstOrNull()?.toString()

            val response = postDetailRepository.getPostByPostId(postId)

            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
                is BaseResponse.Success -> {
                    var post = response.data

                    if (myUserIdStr != null) {
                        val amILiked = post.likes?.any { likeDto ->
                            likeDto.user?.id?.toString() == myUserIdStr
                        } ?: false
                        post = post.copy(isLiked = amILiked)
                    }

                    updateUiState(UiState.Success(post, "Success"))
                    updateState { copy(postItem = post) }
                }
            }
        }
    }
}