package com.wexec.sempati.feature.main.addpost

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.feature.main.addpet.PetRepository
import com.wexec.sempati.feature.main.discovery.component.data.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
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
            is AddPostIntent.ProcessMedia -> {
                processMedia(intent.context, intent.uris)
            }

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
                    if (index != -1) {
                        val newParts = selectedMediaParts.toMutableList().apply {
                            if (index < size) removeAt(index)
                        }
                        copy(
                            selectedMediaUris = selectedMediaUris - intent.uri,
                            selectedMediaParts = newParts
                        )
                    } else {
                        this
                    }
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
                    copy(latitude = intent.latitude, longitude = intent.longitude)
                }
            }

            AddPostIntent.CreatePost -> createPost()

            is AddPostIntent.SetDescription -> {
                updateState { copy(description = intent.description) }
            }

            is AddPostIntent.SetPostType -> {
                updateState { copy(selectedPostType = intent.type) }
            }

            is AddPostIntent.SetMediaPermission -> {
                updateState {
                    copy(
                        isMediaPermissionAsked = true,
                        isMediaPermissionGranted = intent.granted
                    )
                }
            }

            AddPostIntent.Refresh -> getPets()
        }
    }

    private fun processMedia(context: Context, uris: List<Uri>) {
        viewModelScope.launch(Dispatchers.IO) {
            updateUiState(UiState.Loading)

            val newParts = mutableListOf<MultipartBody.Part>()
            val validUris = mutableListOf<Uri>()

            uris.forEach { uri ->
                try {
                    val contentResolver = context.contentResolver

                    val type = contentResolver.getType(uri) ?: "application/octet-stream"

                    val extension =
                        MimeTypeMap.getSingleton().getExtensionFromMimeType(type) ?: "bin"

                    val inputStream = contentResolver.openInputStream(uri)
                    val bytes = inputStream?.readBytes()
                    inputStream?.close()

                    if (bytes != null) {
                        val requestBody = bytes.toRequestBody(type.toMediaTypeOrNull())

                        val fileName = "media_${System.currentTimeMillis()}.$extension"

                        val part = MultipartBody.Part.createFormData(
                            "images",
                            fileName,
                            requestBody
                        )
                        newParts.add(part)
                        validUris.add(uri)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            withContext(Dispatchers.Main) {
                updateState {
                    copy(
                        selectedMediaUris = selectedMediaUris + validUris,
                        selectedMediaParts = selectedMediaParts + newParts
                    )
                }
                updateUiState(UiState.Success(null, ""))
            }
        }
    }

    private fun getPets() {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = petRepository.getPets()
            when (response) {
                is BaseResponse.Error -> errorHandling(response.error)
                is BaseResponse.Success -> {
                    updateState { copy(pets = response.data) }
                    updateUiState(UiState.Success(response.data, "")) // Gerekirse açılabilir
                }
            }
        }
    }

    private fun createPost() {
        val state = uiDataState.value
        viewModelScope.launch {

            val isLostPost = state.selectedPostType == Post.PostType.LOST_POST
            val hasLocation = !state.latitude.isNullOrEmpty() && !state.longitude.isNullOrEmpty()

            if (isLostPost && !hasLocation) {
                updateUiState(UiState.Error(-1, "Kayıp ilanlarında konum bilgisi zorunludur."))
                return@launch
            }

            updateUiState(UiState.Loading)
            val response = addPostRepository.createPost(uiDataState.value)

            when (response) {
                is BaseResponse.Success -> {
                    updateUiState(UiState.Success(response.data, "Paylaşım Onay Sürecinde"))
                    updateState { AddPostDataState() }
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        }
    }
}