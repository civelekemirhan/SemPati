package com.wexec.sempati.feature.main.discovery

import com.wexec.sempati.core.common.api.DiscoveryApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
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

}
