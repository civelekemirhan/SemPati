package com.wexec.sempati.feature.main.postdetail

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    private val postDetailRepository: PostDetailRepository
) : CoreViewModel<PostDetailDataState, PostDetailIntent>(PostDetailDataState()) {

    override suspend fun handleIntent(intent: PostDetailIntent) {
        when (intent) {
            is PostDetailIntent.LoadPostDetail -> getPostDetail(intent.postId)
        }
    }

    private fun getPostDetail(postId: Int) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)

            val response = postDetailRepository.getPostByPostId(postId)

            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
                is BaseResponse.Success -> {
                    updateUiState(UiState.Success(response.data, "Success"))
                    updateState {
                        copy(
                            postItem = response.data
                        )
                    }
                }
            }
        }
    }
}