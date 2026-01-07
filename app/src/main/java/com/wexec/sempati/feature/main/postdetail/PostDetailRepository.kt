package com.wexec.sempati.feature.main.postdetail

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.PostItem

interface PostDetailRepository {
    suspend fun getPostByPostId(postId: Int): BaseResponse<PostItem>

    suspend fun deletePost(postId: Int): BaseResponse<String>
}