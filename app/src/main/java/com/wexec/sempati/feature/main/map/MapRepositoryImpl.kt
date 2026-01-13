package com.wexec.sempati.feature.main.map

import android.location.Geocoder
import com.google.android.gms.maps.model.LatLng
import com.wexec.sempati.core.common.api.MapApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.MapRequest
import com.wexec.sempati.core.common.model.PostPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MapRepositoryImpl @Inject constructor(
    private val mapApiService: MapApiService,
    private val geocoder: Geocoder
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

    @Suppress("DEPRECATION")
    override suspend fun getLatLngFromAddress(addressName: String): LatLng? {
        return withContext(Dispatchers.IO) {
            try {
                val addresses = geocoder.getFromLocationName(addressName, 1)
                if (!addresses.isNullOrEmpty()) {
                    val location = addresses[0]
                    LatLng(location.latitude, location.longitude)
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

}