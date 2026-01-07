package com.wexec.sempati.feature.main.petstory

import androidx.compose.runtime.snapshots.toInt
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.main.addpet.PetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class PetStoryViewModel @Inject constructor(
    private val petRepository: PetRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<PetStoryDataState, PetStoryIntent>(PetStoryDataState()) {

    init {
        viewModelScope.launch {
            val currentUserId = dataStoreManager.getUserId.firstOrNull()
            updateState { copy(currentUserId = currentUserId) }
        }
    }

    override suspend fun handleIntent(intent: PetStoryIntent) {
        when (intent) {
            is PetStoryIntent.LoadPetStories -> loadPetData(intent.petId)
            is PetStoryIntent.DeletePet -> deletePet(intent.petId)
            is PetStoryIntent.SubmitUpdate -> updatePetInfo(intent)
        }
    }

    private fun loadPetData(petId: Int) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)

            val currentUserId = uiDataState.value.currentUserId
                ?: dataStoreManager.getUserId.firstOrNull()

            val petInfoDeferred = async { petRepository.getPetInfoById(petId) }
            val petPostsDeferred = async { petRepository.getPetPosts(petId) }
            val myPetsDeferred = async { petRepository.getPets() }

            val petInfoResponse = petInfoDeferred.await()
            val postsResponse = petPostsDeferred.await()
            val myPetsResponse = myPetsDeferred.await()

            if (petInfoResponse is BaseResponse.Success) {
                val petData = petInfoResponse.data

                // Sahiplik Kontrolü
                var isOwner = false
                if (myPetsResponse is BaseResponse.Success) {
                    isOwner = myPetsResponse.data.any { it.id?.toInt() == petId }
                }

                val posts = if (postsResponse is BaseResponse.Success) {
                    postsResponse.data.content ?: emptyList()
                } else {
                    emptyList()
                }

                if (!isOwner && posts.isNotEmpty()) {
                    val firstPostOwnerId = posts.first().user?.id?.toInt()
                    if (currentUserId != null && firstPostOwnerId == currentUserId) {
                        isOwner = true
                    }
                }

                val allImages = posts.flatMap { it.mediaUrls ?: emptyList() }

                // Resim Belirleme
                val userProfileIcon = posts.firstOrNull()?.user?.profileIcon
                val finalProfileImage = petData.profilePictureUrl ?: userProfileIcon

                updateState {
                    copy(
                        petId = petId,
                        petName = petData.name ?: "",
                        petGenus = petData.genus ?: "Bilinmiyor", // Kedi/Köpek
                        petBreed = petData.breed ?: "Bilinmiyor", // Tekir/Golden
                        petAge = petData.age?.toString() ?: "",
                        isNeutered = petData.neutered ?: false,
                        profileImageUrl = finalProfileImage,
                        currentUserId = currentUserId,
                        isOwner = isOwner,
                        posts = posts,
                        imageUrls = allImages
                    )
                }
                updateUiState(UiState.Success(null, ""))

            } else if (petInfoResponse is BaseResponse.Error) {
                errorHandling(petInfoResponse.error)
            }
        }
    }

    private fun deletePet(petId: Int) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = petRepository.deletePet(petId)
            when (response) {
                is BaseResponse.Error -> errorHandling(response.error)
                is BaseResponse.Success -> updateUiState(
                    UiState.Success(
                        response.data,
                        "Dostun başarıyla silindi"
                    )
                )
            }
        }
    }

    private fun updatePetInfo(intent: PetStoryIntent.SubmitUpdate) {
        viewModelScope.launch {
            val currentId = uiDataState.value.petId
            if (currentId == -1) return@launch

            updateUiState(UiState.Loading)

            // Resim yoksa boş part
            val imageToSend = intent.image ?: MultipartBody.Part.createFormData(
                "image",
                "",
                RequestBody.create(null, ByteArray(0))
            )

            val response = petRepository.updatePet(
                petId = currentId,
                name = intent.name,
                genus = intent.genus, // Kedi/Köpek
                breed = intent.breed, // Tekir/Golden
                age = intent.age.toIntOrNull() ?: 0,
                image = imageToSend,
                isNeutered = intent.isNeutered
            )

            when (response) {
                is BaseResponse.Success -> {
                    updateState {
                        copy(
                            petName = response.data.name ?: intent.name,
                            petAge = (response.data.age ?: intent.age).toString(),
                            petBreed = response.data.breed ?: intent.breed,
                            petGenus = response.data.genus ?: intent.genus,
                            isNeutered = response.data.neutered ?: intent.isNeutered
                        )
                    }
                    updateUiState(UiState.Success(null, "Bilgiler güncellendi"))
                }

                is BaseResponse.Error -> errorHandling(response.error)
            }
        }
    }
}