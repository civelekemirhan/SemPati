package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.CommentRequest
import com.wexec.sempati.core.common.model.CommentDto
import com.wexec.sempati.core.common.model.PostPayload
import com.wexec.sempati.core.common.util.ApiConstants
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface DiscoveryApiService {

    @GET(ApiConstants.Post.BASE)
    suspend fun getAllPost(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("type") type: String?,
        @Query("seed") seed: String?
    ): ApiResponse<PostPayload>

    @POST(ApiConstants.Post.TOGGLE_LIKE)
    suspend fun likePost(
        @Path("postId") postId: Int,
    ): ApiResponse<String>


    @POST(ApiConstants.Post.ADD_COMMENT)
    suspend fun commentPost(
        @Path("postId") postId: Int,
        @Body commentRequest: CommentRequest
    ): ApiResponse<CommentDto>


    @DELETE(ApiConstants.Post.DELETE_COMMENT)
    suspend fun deleteComment(
        @Path("commentId") commentId: Int
    ): ApiResponse<String>

}
