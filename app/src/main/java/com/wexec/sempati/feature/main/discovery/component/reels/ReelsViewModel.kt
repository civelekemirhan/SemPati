package com.wexec.sempati.feature.main.discovery.component.reels

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.LikeDto
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.UserDto
import com.wexec.sempati.feature.main.addpet.PetRepository // Repository'yi import etmeyi unutma
import com.wexec.sempati.feature.main.discovery.DiscoveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReelsViewModel @Inject constructor(
    private val repository: DiscoveryRepository,
    private val petRepository: PetRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<ReelsUiDataState, ReelsIntent>(ReelsUiDataState()) {

    private val PAGE_SIZE = 10

    init {
        initializeData()
    }

    private fun initializeData() {
        viewModelScope.launch {
            val userId = dataStoreManager.getUserId.firstOrNull()?.toString()
            updateState { copy(currentUserId = userId) }
            loadReels(isFirstLoad = true)
        }
    }

    override suspend fun handleIntent(intent: ReelsIntent) {
        when (intent) {
            ReelsIntent.LoadNextPage -> {
                if (uiDataState.value.isLastPage) return
                if (!uiDataState.value.isLoading) loadReels(isFirstLoad = false)
            }
            is ReelsIntent.LikePost -> likePost(intent.postId)
            is ReelsIntent.MakeComment -> makeComment(intent.postId, intent.comment)
            is ReelsIntent.DeleteComment -> deleteComment(intent.postId, intent.commentId)
        }
    }

    private fun loadReels(isFirstLoad: Boolean) {
        viewModelScope.launch {
            if (!isFirstLoad && (uiDataState.value.isLoading || uiDataState.value.isLastPage)) return@launch

            val currentPage = if (isFirstLoad) 0 else uiDataState.value.page
            val currentSeed =
                if (isFirstLoad) (0..1000).random().toString() else uiDataState.value.seed
                    ?: (0..1000).random().toString()

            if (isFirstLoad) {
                updateState {
                    copy(
                        isLoading = true,
                        page = 0,
                        reelsList = emptyList(),
                        seed = currentSeed,
                        isLastPage = false
                    )
                }
            } else {
                updateState { copy(isLoading = true) }
            }

            val myUserIdStr = uiDataState.value.currentUserId

            val response = repository.getAllPost(
                page = currentPage,
                size = PAGE_SIZE,
                type = null,
                seed = currentSeed
            )

            when (response) {
                is BaseResponse.Success -> {
                    val rawItems = response.data?.content ?: emptyList()
                    val isLastFromApi = response.data?.last ?: true

                    val basicProcessedItems = rawItems
                        .filter { !it.mediaUrls.isNullOrEmpty() }
                        .map { post ->
                            val amILiked = if (myUserIdStr != null && myUserIdStr != "null") {
                                post.likes?.any { it.user?.id?.toString() == myUserIdStr } ?: false
                            } else false
                            post.copy(isLiked = amILiked)
                        }
                    val fullyEnrichedItems = basicProcessedItems.map { post ->
                        async {
                            if (post.taggedPetIds.isNullOrEmpty()) {
                                post
                            } else {
                                val petDetails = post.taggedPetIds.map { petId ->
                                    async {
                                        val petResponse =
                                            petRepository.getPetInfoById(petId.toInt())
                                        if (petResponse is BaseResponse.Success) petResponse.data else null
                                    }
                                }.awaitAll().filterNotNull()
                                post.copy(taggedPets = petDetails)
                            }
                        }
                    }.awaitAll()

                    val currentList = if (isFirstLoad) emptyList() else uiDataState.value.reelsList
                    val updatedList = (currentList + fullyEnrichedItems).distinctBy { it.id }
                    val didListGrow = updatedList.size > currentList.size

                    if (isLastFromApi) {
                        updateState {
                            copy(
                                reelsList = updatedList,
                                isLoading = false,
                                isLastPage = true
                            )
                        }
                    } else if (!didListGrow) {
                        Log.d("ReelsVM", "Sayfa verimsizdi, atlanıyor...")
                        updateState { copy(page = currentPage + 1, isLoading = false) }
                        loadReels(isFirstLoad = false)
                    } else {
                        updateState {
                            copy(
                                reelsList = updatedList,
                                page = currentPage + 1,
                                isLastPage = false,
                                isLoading = false
                            )
                        }
                    }
                }

                is BaseResponse.Error -> {
                    updateState { copy(isLoading = false) }
                    Log.e("ReelsVM", "Hata: ${response.error.message}")
                }
            }
        }
    }


    private fun likePost(postId: Long) {
        val currentList = uiDataState.value.reelsList.toMutableList()
        val index = currentList.indexOfFirst { it.id == postId }

        if (index != -1) {
            val post = currentList[index]
            val newIsLiked = !post.isLiked

            val currentLikes = post.likes?.toMutableList() ?: mutableListOf()
            val myUserIdStr = uiDataState.value.currentUserId
            val myUserId = myUserIdStr?.toLongOrNull() ?: 0L

            if (newIsLiked) {

                val myLike = LikeDto(
                    id = System.currentTimeMillis(),
                    user = UserDto(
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
            updateState { copy(reelsList = currentList.toList()) }

            viewModelScope.launch {
                try {
                    repository.toggleLike(postId.toInt())
                } catch (e: Exception) {
                }
            }
        }
    }

    private fun makeComment(postId: Long, text: String) {
        viewModelScope.launch {
            val response = repository.makeComment(postId.toInt(), text)
            if (response is BaseResponse.Success) {
                val currentList = uiDataState.value.reelsList.toMutableList()
                val index = currentList.indexOfFirst { it.id == postId }
                if (index != -1) {
                    val post = currentList[index]
                    val updatedComments = ArrayList(post.comments ?: emptyList())
                    updatedComments.add(response.data)
                    currentList[index] = post.copy(comments = updatedComments)
                    updateState { copy(reelsList = currentList.toList()) }
                }
            }
        }
    }

    private fun deleteComment(postId: Int, commentId: Int) {
        viewModelScope.launch {
            val response = repository.deleteComment(commentId)
            if (response is BaseResponse.Success) {
                val currentList = uiDataState.value.reelsList.toMutableList()
                val index = currentList.indexOfFirst { it.id?.toInt() == postId }
                if (index != -1) {
                    val post = currentList[index]
                    val updatedComments = post.comments?.filter { it.id?.toInt() != commentId }
                    currentList[index] = post.copy(comments = updatedComments)
                    updateState { copy(reelsList = currentList.toList()) }
                }
            }
        }
    }
}