package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.PostPayload
import com.wexec.sempati.core.common.util.ApiConstants
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface DiscoveryApiService {

    @GET(ApiConstants.Post.BASE)
    suspend fun getAllPost(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("type") type: String?,
        @Query("seed") seed: String?
    ): ApiResponse<PostPayload>

//    @POST
//    suspend fun likePost(
//        @Query("postId") postId: Long,
//        @Query("userId") userId: Long
//    ): ApiResponse<>
//
//
//    @POST
//    suspend fun unlikePost(
//        @Query("postId") postId: Long,
//        @Query("userId") userId: Long
//    ): ApiResponse<>
//
//    @POST
//    suspend fun commentPost(
//        @Query("postId") postId: Long,
//        @Query("userId") userId: Long,
//    ) : ApiResponse<>
//
//    @POST
//    suspend fun deletePost(
//        @Query("postId") postId: Long,
//        @Query("userId") userId: Long,
//    ): ApiResponse<>


}
