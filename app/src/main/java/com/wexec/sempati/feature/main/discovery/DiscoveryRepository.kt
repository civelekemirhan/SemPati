package com.wexec.sempati.feature.main.discovery

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.PostPayload

interface DiscoveryRepository {

    suspend fun getAllPost(
        page: Int,
        size: Int,
        type: String?,
        seed: String?
    ): BaseResponse<PostPayload>

}
