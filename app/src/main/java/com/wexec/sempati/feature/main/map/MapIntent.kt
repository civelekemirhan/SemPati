package com.wexec.sempati.feature.main.map

import com.wexec.sempati.core.common.model.PlaceResult
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.VetUiModel

sealed interface MapIntent {
    data class LoadNearbyVets(
        val latitude: Double,
        val longitude: Double,
        val type: String
    ) : MapIntent

    data class LoadNearbyPetsPost(
        val latitude: Double,
        val longitude: Double,
        val distance: Int,
        val type: String,
        val page: Int,
        val size: Int
    ) : MapIntent

    data class OnTabSelected(val index: Int) : MapIntent
    data class SelectVet(val vet: PlaceResult?) : MapIntent

    data class SelectPost(val post: PostItem?) : MapIntent

    data class SearchLocation(val query: String) : MapIntent
    object ClearSearch : MapIntent
}