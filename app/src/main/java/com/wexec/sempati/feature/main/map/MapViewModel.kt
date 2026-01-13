package com.wexec.sempati.feature.main.map

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.BuildConfig
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.api.GooglePlacesClient
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.MapRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository
) : CoreViewModel<MapDataState, MapIntent>(MapDataState()) {

    override suspend fun handleIntent(intent: MapIntent) {
        when (intent) {
            is MapIntent.LoadNearbyVets -> loadNearbyVets(
                intent.latitude,
                intent.longitude,
                intent.type
            )

            is MapIntent.LoadNearbyPetsPost -> loadNearbyPetsPost(
                intent.latitude,
                intent.longitude,
                intent.distance,
                intent.type,
                intent.page,
                intent.size
            )

            is MapIntent.OnTabSelected -> {
                updateState { copy(selectedTab = intent.index) }
                uiDataState.value.searchedLocation?.let { loc ->
                    refreshDataForLocation(loc.latitude, loc.longitude)
                }
            }

            is MapIntent.SelectVet -> updateState {
                copy(
                    selectedVet = intent.vet,
                    selectedPost = null
                )
            }

            is MapIntent.SelectPost -> updateState {
                copy(
                    selectedPost = intent.post,
                    selectedVet = null
                )
            }

            is MapIntent.SearchLocation -> searchLocation(intent.query)

            is MapIntent.ClearSearch -> {
                updateState {
                    copy(
                        searchedLocation = null,
                        selectedTab = 0
                    )
                }
            }
        }
    }

    private fun searchLocation(query: String) {
        viewModelScope.launch {
            updateState { copy(isSearching = true) }

            val latLng = mapRepository.getLatLngFromAddress(query)

            if (latLng != null) {
                updateState {
                    copy(
                        searchedLocation = latLng,
                        isSearching = false,
                        selectedTab = 0
                    )
                }


                refreshDataForLocation(latLng.latitude, latLng.longitude)
            } else {
                updateState { copy(isSearching = false) }
                updateUiState(UiState.Error(-1, "Konum bulunamadı"))
            }
        }
    }

    private fun refreshDataForLocation(lat: Double, lng: Double) {
        val currentTab = MapTab.entries[uiDataState.value.selectedTab]

        if (currentTab.googleType != null) {
            loadNearbyVets(lat, lng, currentTab.googleType)
        } else if (currentTab.postType != null) {
            loadNearbyPetsPost(
                latitude = lat,
                longitude = lng,
                distance = 10,
                type = currentTab.postType,
                page = 0,
                size = 20
            )
        }
    }

    private fun loadNearbyVets(latitude: Double, longitude: Double, type: String) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            updateState { copy(posts = emptyList(), vets = emptyList()) }

            try {
                val response = GooglePlacesClient.api.getNearbyVets(
                    location = "$latitude,$longitude",
                    radius = 10000,
                    apiKey = BuildConfig.MAPS_API_KEY,
                    type = type
                )

                updateState { copy(vets = response.results) }
                updateUiState(UiState.Success(response.results, ""))

            } catch (e: Exception) {
                updateUiState(UiState.Error(-1, e.message))
            }
        }
    }

    private fun loadNearbyPetsPost(
        latitude: Double,
        longitude: Double,
        distance: Int,
        type: String,
        page: Int,
        size: Int
    ) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            updateState { copy(vets = emptyList(), posts = emptyList()) }

            try {
                val response = mapRepository.getNearbyPosts(
                    MapRequest(
                        latitude,
                        longitude,
                        distance,
                        type,
                        page,
                        size
                    )
                )
                when (response) {
                    is BaseResponse.Error -> errorHandling(response.error)
                    is BaseResponse.Success -> {
                        updateState { copy(posts = response.data.content) }
                        updateUiState(UiState.Success(response.data, ""))
                    }
                }
            } catch (e: Exception) {
                updateUiState(UiState.Error(-1, e.message))
            }
        }
    }
}