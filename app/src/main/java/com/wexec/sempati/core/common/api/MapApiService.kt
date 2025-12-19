package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.PostPayload
import com.wexec.sempati.core.common.util.ApiConstants
import retrofit2.http.GET
import retrofit2.http.Query

interface MapApiService {

    @GET(ApiConstants.Post.NEARBY)
    suspend fun getNearbyPosts(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("distance") distance: Int,
        @Query("type") type: String,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): ApiResponse<PostPayload>

}