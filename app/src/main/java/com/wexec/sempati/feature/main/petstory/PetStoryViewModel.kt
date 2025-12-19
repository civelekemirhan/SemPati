package com.wexec.sempati.feature.main.petstory

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.feature.main.addpet.PetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PetStoryViewModel @Inject constructor(
    private val petRepository: PetRepository
) : CoreViewModel<PetStoryDataState, PetStoryIntent>(PetStoryDataState()) {

    override suspend fun handleIntent(intent: PetStoryIntent) {
        when (intent) {
            is PetStoryIntent.LoadPetStories -> getPetPosts(intent.petId)
        }
    }

    private fun getPetPosts(petId: Int) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = petRepository.getPetPosts(petId)

            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    val posts = response.data.content ?: emptyList()
                    val allImages = posts.flatMap { it.mediaUrls ?: emptyList() }
                    Log.d("PetStoryViewModel", "Resimler: $allImages")
                    if (allImages.isEmpty()) {
                        updateUiState(UiState.Success(null, "Henüz hikaye yok"))
                    } else {
                        updateUiState(UiState.Success(response.data, ""))
                        updateState {
                            copy(
                                imageUrls = allImages
                            )
                        }
                    }
                }
            }
        }
    }
}