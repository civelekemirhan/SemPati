package com.wexec.sempati.feature.main.discovery

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.CommentDto
import com.wexec.sempati.core.common.model.PostPayload

interface DiscoveryRepository {

    suspend fun getAllPost(
        page: Int,
        size: Int,
        type: String?,
        seed: String?
    ): BaseResponse<PostPayload>

    suspend fun toggleLike(
        postId: Int
    ): BaseResponse<String>

    suspend fun makeComment(
        postId: Int,
        comment: String
    ): BaseResponse<CommentDto>

    suspend fun deleteComment(
        commentId: Int
    ): BaseResponse<String>
}
