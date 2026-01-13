package com.wexec.sempati.feature.main.discovery

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.main.addpet.PetRepository
import com.wexec.sempati.feature.main.discovery.component.data.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async     // EKLENDİ
import kotlinx.coroutines.awaitAll  // EKLENDİ
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiscoveryViewModel @Inject constructor(
    private val discoveryRepository: DiscoveryRepository,
    private val petRepository: PetRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<DiscoveryDataState, DiscoveryIntent>(DiscoveryDataState()) {

    private val PAGE_SIZE = 15

    init {
        viewModelScope.launch {
            val myUserId = dataStoreManager.getUserId.firstOrNull()
            updateState { copy(currentUserId = myUserId) }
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
            val response = discoveryRepository.deleteComment(commentId)
            when (response) {
                is BaseResponse.Success -> {
                    val currentList = uiDataState.value.postList.toMutableList()
                    val index = currentList.indexOfFirst { it.id?.toInt() == postId }
                    if (index != -1) {
                        val post = currentList[index]
                        val updatedComments = post.comments?.filter { it.id?.toInt() != commentId }
                        currentList[index] = post.copy(comments = updatedComments)
                        updateState { copy(postList = currentList.toList()) }
                    }
                }

                is BaseResponse.Error -> errorHandling(response.error)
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
                        updateState { copy(postList = currentList.toList()) }
                    }
                }

                is BaseResponse.Error -> errorHandling(response.error)
            }
        }
    }

    private fun likePost(postId: Long) {
        val currentList = uiDataState.value.postList.toMutableList()
        val index = currentList.indexOfFirst { it.id == postId }

        if (index != -1) {
            val post = currentList[index]
            val newIsLiked = !post.isLiked

            val currentLikes = post.likes?.toMutableList() ?: mutableListOf()
            val myUserIdStr = uiDataState.value.currentUserId
            val myUserId = myUserIdStr?.toInt()?.toLong() ?: 0L

            if (newIsLiked) {
                val myLike = com.wexec.sempati.core.common.model.LikeDto(
                    id = System.currentTimeMillis(),
                    user = com.wexec.sempati.core.common.model.UserDto(
                        id = myUserId,
                        nickname = "Sen",
                        profileIcon = null,
                        email = null, gender = null, bio = null, pets = null, posts = null
                    )
                )
                currentLikes.add(0, myLike)
            } else {
                currentLikes.removeAll { it.user?.id == myUserId }
            }

            val newLikeCount = currentLikes.size

            val updatedPost = post.copy(
                isLiked = newIsLiked,
                likeCount = newLikeCount,
                likes = currentLikes
            )

            currentList[index] = updatedPost
            updateState { copy(postList = currentList.toList()) }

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
                        async {
                            val amILiked = if (myUserIdStr != null && myUserIdStr != "null") {
                                post.likes?.any { likeDto ->
                                    val likerId = likeDto.user?.id?.toString()
                                    likerId == myUserIdStr
                                } ?: false
                            } else {
                                false
                            }
                            val resolvedPets = if (!post.taggedPetIds.isNullOrEmpty()) {
                                post.taggedPetIds.map { petId ->
                                    async {
                                        val petRes = petRepository.getPetInfoById(petId.toInt())
                                        if (petRes is BaseResponse.Success) petRes.data else null
                                    }
                                }.awaitAll().filterNotNull()
                            } else {
                                null
                            }

                            post.copy(
                                isLiked = amILiked,
                                taggedPets = resolvedPets
                            )
                        }
                    }.awaitAll()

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