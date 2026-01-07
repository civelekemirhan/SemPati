package com.wexec.sempati.feature.main.discovery.component.reels

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.main.discovery.DiscoveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReelsViewModel @Inject constructor(
    private val repository: DiscoveryRepository,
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
                // EĞER SON SAYFADAYSAK KESİNLİKLE YENİ İSTEK ATMA
                if (uiDataState.value.isLastPage) {
                    Log.d("ReelsVM", "🛑 Zaten son sayfadayız, istek atılmadı.")
                    return
                }

                // Yükleme devam ediyorsa bekle
                if (!uiDataState.value.isLoading) {
                    loadReels(isFirstLoad = false)
                }
            }

            is ReelsIntent.LikePost -> likePost(intent.postId)
            is ReelsIntent.MakeComment -> makeComment(intent.postId, intent.comment)
            is ReelsIntent.DeleteComment -> deleteComment(intent.postId, intent.commentId)
        }
    }

    private fun loadReels(isFirstLoad: Boolean) {
        viewModelScope.launch {
            // Güvenlik: Yükleniyorsa veya BİTTİYSE işlem yapma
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
                    val isLastFromApi = response.data?.last ?: true // API "Bitti" dedi mi?

                    // --- İŞLEME VE FİLTRELEME ---
                    val processedItems = rawItems
                        .filter { !it.mediaUrls.isNullOrEmpty() } // Medyasızları at
                        .map { post ->
                            val amILiked = if (myUserIdStr != null && myUserIdStr != "null") {
                                post.likes?.any { it.user?.id?.toString() == myUserIdStr } ?: false
                            } else false
                            post.copy(isLiked = amILiked)
                        }

                    val currentList = if (isFirstLoad) emptyList() else uiDataState.value.reelsList

                    // Listeyi birleştir ve kopyaları temizle
                    val updatedList = (currentList + processedItems).distinctBy { it.id }

                    // Liste gerçekten büyüdü mü?
                    val didListGrow = updatedList.size > currentList.size

                    // --- KARAR ANI ---

                    if (isLastFromApi) {
                        // 1. API "Son sayfa" dediyse: Kaydet ve Dükkanı Kapat.
                        updateState {
                            copy(
                                reelsList = updatedList,
                                isLoading = false,
                                isLastPage = true // ARTIK BİTTİ
                            )
                        }
                        Log.d("ReelsVM", "🏁 Tüm veriler çekildi. Son sayfa.")
                    } else if (!didListGrow) {
                        // 2. API devam dedi ama elimizdeki veriler çöp çıktı (Filtrelendi/Duplicate).
                        // Kullanıcıyı bekletme, hemen sonraki sayfayı dene.
                        Log.d("ReelsVM", "⚠️ Sayfa $currentPage verimsizdi, otomatik atlanıyor...")
                        updateState { copy(page = currentPage + 1, isLoading = false) }
                        loadReels(isFirstLoad = false) // Recursive (Kendini tekrar çağır)
                    } else {
                        // 3. Her şey yolunda, yeni veri geldi.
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
            val currentCount = post.likeCount ?: 0
            val newLikeCount = if (newIsLiked) currentCount + 1 else maxOf(0, currentCount - 1)
            currentList[index] = post.copy(isLiked = newIsLiked, likeCount = newLikeCount)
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