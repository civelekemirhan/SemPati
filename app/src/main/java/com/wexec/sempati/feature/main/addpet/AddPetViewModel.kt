package com.wexec.sempati.feature.main.addpet

import com.wexec.sempati.core.common.CoreViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import javax.inject.Inject


@HiltViewModel
class AddPetViewModel @Inject constructor(
) : CoreViewModel<AddPetDataState, AddPetIntent>(AddPetDataState()) {

    override suspend fun handleIntent(intent: AddPetIntent) {
        when (intent) {
            is AddPetIntent.SetPetName -> updateState { copy(petName = intent.petName) }
            is AddPetIntent.SetPetAge -> updateState { copy(petAge = intent.petAge) }
            is AddPetIntent.SetPetGender -> updateState { copy(petGender = intent.petGender) }
            is AddPetIntent.SetPetGenus -> updateState { copy(petGenus = intent.petGenus) }
            is AddPetIntent.SetPetBreed -> updateState { copy(petBreed = intent.petBreed) }
            is AddPetIntent.SetPetProfilePictureUrl -> updateState { copy(petProfilePictureUrl = intent.petProfilePictureUrl) }
            is AddPetIntent.SetIsNeutered -> updateState { copy(isNeutered = intent.isNeutered) }

            AddPetIntent.CreatePet -> {

                updateState { copy(isSaving = true) }


                delay(1000)


                updateState { copy(isSaving = false, saveSuccessful = true) }
            }
        }
    }

}