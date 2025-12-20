package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.util.ApiConstants
import retrofit2.http.GET
import retrofit2.http.Path

interface PostDetailApiService {


    @GET(ApiConstants.User.GET_POST_BY_ID)
    suspend fun getPostByPostId(
        @Path("postId") postId: Int
    ): ApiResponse<PostItem>


}