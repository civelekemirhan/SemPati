package com.wexec.sempati.feature.main.map

import com.wexec.sempati.core.common.api.MapApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.MapRequest
import com.wexec.sempati.core.common.model.PostPayload
import javax.inject.Inject

class MapRepositoryImpl @Inject constructor(
    private val mapApiService: MapApiService
) : MapRepository, CoreRepository() {
    override suspend fun getNearbyPosts(mapRequest: MapRequest): BaseResponse<PostPayload> {
        return safeApiCall {
            mapApiService.getNearbyPosts(
                mapRequest.latitude,
                mapRequest.longitude,
                mapRequest.distance,
                mapRequest.type,
                mapRequest.page,
                mapRequest.size
            )
        }
    }

}