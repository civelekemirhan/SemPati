package com.wexec.sempati.feature.main.map

import com.google.android.gms.maps.model.LatLng
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.MapRequest
import com.wexec.sempati.core.common.model.PostPayload

interface MapRepository {
    suspend fun getNearbyPosts(
        mapRequest: MapRequest
    ): BaseResponse<PostPayload>

    suspend fun getLatLngFromAddress(addressName: String): LatLng?
}