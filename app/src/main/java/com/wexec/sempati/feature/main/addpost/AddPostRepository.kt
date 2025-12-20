package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.PostResponseDto

interface AddPostRepository {
    suspend fun createPost(state: AddPostDataState): BaseResponse<PostResponseDto>

}