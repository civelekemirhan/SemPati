package com.wexec.sempati.feature.main.postdetail

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.LikeDto
import com.wexec.sempati.core.common.model.UserDto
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
            is PostDetailIntent.DeleteComment -> {
                deleteComment(intent.commentId)
            }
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
    private fun deleteComment(commentId: Int) {
        viewModelScope.launch {
            val response = discoveryRepository.deleteComment(commentId)
            when (response) {
                is BaseResponse.Success -> {
                    val currentPost = uiDataState.value.postItem ?: return@launch

                    val updatedComments = currentPost.comments?.filter {
                        it.id?.toInt() != commentId
                    }

                    val updatedPost = currentPost.copy(comments = updatedComments)

                    updateState { copy(postItem = updatedPost) }
                }

                is BaseResponse.Error -> errorHandling(response.error)
            }
        }
    }

    private fun likePost(postId: Int) {
        val currentPost = uiDataState.value.postItem ?: return
        val myUserId = uiDataState.value.currentUserId ?: return

        val newIsLiked = !currentPost.isLiked

        val currentLikes = currentPost.likes?.toMutableList() ?: mutableListOf()

        if (newIsLiked) {
            val myLike = LikeDto(
                id = System.currentTimeMillis(),
                user = UserDto(
                    id = myUserId.toLong(),
                    nickname = "Sen",
                    profileIcon = null,
                    email = null, gender = null, bio = null, pets = null, posts = null
                )
            )
            currentLikes.add(0, myLike)
        } else {
            currentLikes.removeAll { it.user?.id?.toInt() == myUserId }
        }

        val newLikeCount = currentLikes.size

        val updatedPost = currentPost.copy(
            isLiked = newIsLiked,
            likeCount = newLikeCount,
            likes = currentLikes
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