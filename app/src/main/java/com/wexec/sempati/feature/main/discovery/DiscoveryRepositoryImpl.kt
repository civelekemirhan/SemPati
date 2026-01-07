package com.wexec.sempati.feature.main.discovery

import com.wexec.sempati.core.common.api.DiscoveryApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.CommentRequest
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.CommentDto
import com.wexec.sempati.core.common.model.PostPayload
import javax.inject.Inject

class DiscoveryRepositoryImpl @Inject constructor(
    private val discoveryApiService: DiscoveryApiService
) : DiscoveryRepository, CoreRepository() {
    override suspend fun getAllPost(
        page: Int,
        size: Int,
        type: String?,
        seed: String?
    ): BaseResponse<PostPayload> {
        return safeApiCall {
            discoveryApiService.getAllPost(page, size, type, seed)
        }
    }

    override suspend fun toggleLike(postId: Int): BaseResponse<String> {
        return safeApiCall {
            discoveryApiService.likePost(postId)
        }
    }

    override suspend fun makeComment(postId: Int, comment: String): BaseResponse<CommentDto> {
        return safeApiCall {
            discoveryApiService.commentPost(postId, CommentRequest(comment))
        }
    }

    override suspend fun deleteComment(commentId: Int): BaseResponse<String> {
        return safeApiCall {
            discoveryApiService.deleteComment(commentId)
        }
    }

}
