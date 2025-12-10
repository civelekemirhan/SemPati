package com.wexec.sempati.feature.main.addpost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.feature.main.component.data.Post
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class MockAnimal(val id: Int, val name: String)

val mockAnimals = listOf(
    MockAnimal(1, "@Pamuk"),
    MockAnimal(2, "@Duman"),
    MockAnimal(3, "@Limon"),
    MockAnimal(4, "@Gölge")
)


class AddPostViewModel : ViewModel() {

    private val _uiDataState = MutableStateFlow(AddPostDataState())
    val uiDataState = _uiDataState.asStateFlow()

    private val _events = MutableSharedFlow<AddPostEvent>()
    val events = _events.asSharedFlow()

    fun onIntent(intent: AddPostIntent) {
        viewModelScope.launch {
            reduce(intent)
        }
    }

    private fun reduce(intent: AddPostIntent) {
        when (intent) {

            is AddPostIntent.SetPostType -> {
                _uiDataState.update { it.copy(selectedPostType = intent.type) }
            }

            is AddPostIntent.SetDescription -> {
                _uiDataState.update { it.copy(description = intent.description) }
            }


            is AddPostIntent.SetAnimal -> {
                _uiDataState.update { state ->
                    val animal = mockAnimals.find { it.id == intent.animalId }

                    state.copy(
                        selectedAnimal = intent.animalId,
                        animalName = animal?.name ?: "",
                        animalAge = "2 Yaşında",
                        animalBreed = "Tekir",
                        animalVaccineStatus = "Tam",
                        animalSpayed = "Evet",
                        animalNotes = "Kronik bir rahatsızlığı yok."
                    )
                }
            }

            is AddPostIntent.RemoveMedia -> {
                _uiDataState.update { state ->

                    val updatedList = state.selectedMediaUrls.filter { it != intent.mediaUrl }
                    state.copy(selectedMediaUrls = updatedList)
                }
            }

            is AddPostIntent.UnselectAnimal -> {
                _uiDataState.update {
                    it.copy(
                        selectedAnimal = null,
                        animalName = "",
                        animalAge = "",
                        animalBreed = "",
                        animalVaccineStatus = "",
                        animalSpayed = "",
                        animalNotes = ""
                    )
                }
            }


            is AddPostIntent.SetMedia -> {
                _uiDataState.update { currentState ->

                    val updatedList = (currentState.selectedMediaUrls + intent.media).distinct()
                    currentState.copy(selectedMediaUrls = updatedList)
                }
            }

            is AddPostIntent.SetLocation -> {
                _uiDataState.update { it.copy(locationString = intent.location) }
            }

            is AddPostIntent.SetLocationPermission -> {
                _uiDataState.update { it.copy(isLocationPermissionGranted = intent.isGranted) }
            }


            is AddPostIntent.SetAnimalName -> _uiDataState.update { it.copy(animalName = intent.name) }
            is AddPostIntent.SetAnimalAge -> _uiDataState.update { it.copy(animalAge = intent.age) }
            is AddPostIntent.SetAnimalBreed -> _uiDataState.update { it.copy(animalBreed = intent.breed) }
            is AddPostIntent.SetVaccineStatus -> _uiDataState.update { it.copy(animalVaccineStatus = intent.status) }
            is AddPostIntent.SetSpayedStatus -> _uiDataState.update { it.copy(animalSpayed = intent.status) }
            is AddPostIntent.SetAnimalNotes -> _uiDataState.update { it.copy(animalNotes = intent.notes) }

            is AddPostIntent.CreatePost -> {
                val state = _uiDataState.value


                val isLostPost = state.selectedPostType == Post.PostType.LOST_POST
                val isAdoption = state.selectedPostType == Post.PostType.ADOPTION_POST
                val isCaretaker = state.selectedPostType == Post.PostType.CARETAKER_REQUEST
                val isStandard = state.selectedPostType == Post.PostType.STANDART_POST


                val isMediaValid = state.selectedMediaUrls.isNotEmpty()
                val isDescriptionValid = state.description.isNotBlank()


                val isAnimalNameValid = isStandard || state.animalName.isNotBlank()


                val isLocationValid = !isLostPost || !state.locationString.isNullOrEmpty()


                val isDetailInfoValid = when {
                    isAdoption -> {
                        state.animalAge.isNotBlank() &&
                                state.animalBreed.isNotBlank() &&
                                state.animalVaccineStatus.isNotBlank() &&
                                state.animalSpayed.isNotBlank()
                    }

                    isCaretaker -> {

                        state.animalAge.isNotBlank() &&
                                state.animalBreed.isNotBlank() &&
                                state.animalNotes.isNotBlank()
                    }

                    else -> true
                }


                val errorMessage = when {
                    !isMediaValid -> "En az 1 fotoğraf veya video eklemelisin."
                    !isDescriptionValid -> "Lütfen bir açıklama yaz."
                    !isAnimalNameValid -> "Hayvanın adını girmelisin."
                    !isLocationValid -> "Kayıp ilanı için konum bilgisi zorunludur."
                    !isDetailInfoValid -> "Lütfen tüm zorunlu alanları doldur."
                    else -> null
                }

                if (errorMessage != null) {
                    _uiDataState.update { it.copy(isError = true, errorMessage = errorMessage) }
                    return
                }


                _uiDataState.update {
                    it.copy(
                        isLoading = true,
                        isError = false,
                        errorMessage = null
                    )
                }

                viewModelScope.launch {

                    kotlinx.coroutines.delay(1500)

                    _events.emit(AddPostEvent.PostCreatedSuccessfully)


                    _uiDataState.update { AddPostDataState() }
                }
            }
        }
    }
}