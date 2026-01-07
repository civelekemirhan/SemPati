package com.wexec.sempati.feature.main.addpet

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AddPetViewModel @Inject constructor(private val petRepository: PetRepository) :
    CoreViewModel<AddPetDataState, AddPetIntent>(AddPetDataState()) {

    override suspend fun handleIntent(intent: AddPetIntent) {
        when (intent) {
            is AddPetIntent.SetPetName -> updateState { copy(petName = intent.petName) }
            is AddPetIntent.SetPetAge -> updateState { copy(petAge = intent.petAge) }
            is AddPetIntent.SetPetGender -> updateState { copy(petGender = intent.petGender) }
            is AddPetIntent.SetPetGenus -> updateState { copy(petGenus = intent.petGenus) }
            is AddPetIntent.SetPetBreed -> updateState { copy(petBreed = intent.petBreed) }
            is AddPetIntent.SetPetImage -> updateState {
                copy(
                    petImageUri = intent.uri,
                    petProfilePictureUrl = intent.part
                )
            }

            is AddPetIntent.SetIsNeutered -> updateState { copy(isNeutered = intent.isNeutered) }

            AddPetIntent.CreatePet -> {
                viewModelScope.launch {
                    updateUiState(UiState.Loading)

                    val response = petRepository.createPet(
                        name = uiDataState.value.petName,
                        genus = uiDataState.value.petGenus,
                        breed = uiDataState.value.petBreed,
                        age = uiDataState.value.petAge.toInt(),
                        image = uiDataState.value.petProfilePictureUrl!!,
                        isNeutered = uiDataState.value.isNeutered
                    )

                    when (response) {
                        is BaseResponse.Success -> {
                            updateUiState(UiState.Success(response.data, "Başarılı"))
                            updateState {
                                AddPetDataState()
                            }
                        }

                        is BaseResponse.Error ->
                            errorHandling(response.error)
                    }
                }
            }
        }
    }

}