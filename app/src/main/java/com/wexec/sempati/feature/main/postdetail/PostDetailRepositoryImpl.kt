package com.wexec.sempati.feature.main.postdetail

import com.wexec.sempati.core.common.api.PostDetailApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.PostItem
import javax.inject.Inject

class PostDetailRepositoryImpl @Inject constructor(
    private val apiService: PostDetailApiService
) : PostDetailRepository, CoreRepository() {
    override suspend fun getPostByPostId(postId: Int): BaseResponse<PostItem> {
        return safeApiCall { apiService.getPostByPostId(postId) }
    }

    override suspend fun deletePost(postId: Int): BaseResponse<String> {
        return safeApiCall {
            apiService.deletePost(postId)
        }
    }
}