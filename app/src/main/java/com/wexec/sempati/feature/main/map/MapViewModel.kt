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
            is MapIntent.LoadNearbyVets -> loadNearbyVets(intent)
            is MapIntent.LoadNearbyPetsPost -> loadNearbyPetsPost(intent)
            is MapIntent.OnTabSelected -> updateState { copy(selectedTab = intent.index) }

            is MapIntent.SelectVet -> updateState {
                copy(selectedVet = intent.vet, selectedPost = null)
            }

            is MapIntent.SelectPost -> updateState {
                copy(selectedPost = intent.post, selectedVet = null)
            }
        }
    }

    private fun loadNearbyVets(intent: MapIntent.LoadNearbyVets) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            updateState { copy(posts = emptyList(), vets = emptyList()) }

            try {
                val response = GooglePlacesClient.api.getNearbyVets(
                    location = "${intent.latitude},${intent.longitude}",
                    radius = 3000,
                    apiKey = BuildConfig.MAPS_API_KEY,
                    type = intent.type
                )

                updateState { copy(vets = response.results) }
                updateUiState(UiState.Success(response.results, ""))

            } catch (e: Exception) {
                updateUiState(UiState.Error(-1, e.message))
            }
        }
    }

    private fun loadNearbyPetsPost(intent: MapIntent.LoadNearbyPetsPost) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            updateState { copy(vets = emptyList(), posts = emptyList()) }

            try {
                val response = mapRepository.getNearbyPosts(
                    MapRequest(
                        intent.latitude,
                        intent.longitude,
                        intent.distance,
                        intent.type,
                        intent.page,
                        intent.size
                    )
                )
                when (response) {
                    is BaseResponse.Error -> {
                        errorHandling(response.error)
                    }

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