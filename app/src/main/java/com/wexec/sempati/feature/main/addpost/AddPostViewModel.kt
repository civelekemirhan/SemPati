package com.wexec.sempati.feature.main.addpost

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.feature.main.addpet.PetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AddPostViewModel @Inject constructor(
    private val addPostRepository: AddPostRepository,
    private val petRepository: PetRepository
) : CoreViewModel<AddPostDataState, AddPostIntent>(AddPostDataState()) {

    init {
        getPets()
    }

    override suspend fun handleIntent(intent: AddPostIntent) {
        when (intent) {

            is AddPostIntent.AddMedia -> {
                updateState {
                    copy(
                        selectedMediaUris = selectedMediaUris + intent.uri,
                        selectedMediaParts = selectedMediaParts + intent.part
                    )
                }
            }

            is AddPostIntent.RemoveMedia -> {
                updateState {
                    val index = selectedMediaUris.indexOf(intent.uri)
                    copy(
                        selectedMediaUris = selectedMediaUris - intent.uri,
                        selectedMediaParts = selectedMediaParts.filterIndexed { i, _ -> i != index }
                    )
                }
            }

            is AddPostIntent.ToggleAnimal -> {
                updateState {
                    val exists = selectedAnimals.any { it.id == intent.pet.id }
                    copy(
                        selectedAnimals = if (exists) {
                            selectedAnimals.filterNot { it.id == intent.pet.id }
                        } else {
                            selectedAnimals + intent.pet
                        }
                    )
                }
            }

            is AddPostIntent.SetLocationPermission -> {
                updateState {
                    copy(
                        isLocationPermissionAsked = true,
                        isLocationPermissionGranted = intent.granted
                    )
                }
            }

            is AddPostIntent.SetLocation -> {
                updateState {
                    copy(
                        latitude = intent.latitude,
                        longitude = intent.longitude
                    )
                }
            }

            AddPostIntent.CreatePost -> createPost()
            is AddPostIntent.SetDescription -> {
                updateState {
                    copy(
                        description = intent.description
                    )
                }
            }

            is AddPostIntent.SetPostType -> {
                updateState {
                    copy(
                        selectedPostType = intent.type
                    )
                }
            }

            is AddPostIntent.SetMediaPermission -> {
                updateState {
                    copy(
                        isMediaPermissionAsked = true,
                        isMediaPermissionGranted = intent.granted
                    )
                }
            }
        }
    }


    private fun getPets() {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = petRepository.getPets()
            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    updateState {
                        copy(
                            pets = response.data
                        )
                    }
                    updateUiState(UiState.Success(response.data, ""))
                }
            }
        }
    }

    private fun createPost() {
        val state = uiDataState.value
        viewModelScope.launch {
            if (state.latitude.isNullOrEmpty() || state.longitude.isNullOrEmpty()) {
                updateUiState(UiState.Error(-1, "Paylaşım yapabilmek için konum izni gereklidir"))
                return@launch
            }
            updateUiState(UiState.Loading)
            val response = addPostRepository.createPost(
                uiDataState.value
            )

            when (response) {
                is BaseResponse.Success -> {
                    updateUiState(UiState.Success(Unit, "Paylaşım oluşturuldu"))
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        }
    }

}

