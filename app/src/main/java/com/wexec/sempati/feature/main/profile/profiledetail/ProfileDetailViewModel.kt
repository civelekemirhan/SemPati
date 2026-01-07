package com.wexec.sempati.feature.main.profile.profiledetail

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.main.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileDetailViewModel @Inject constructor(
    private val repository: ProfileRepository,
) : CoreViewModel<ProfileDetailDataState, ProfileDetailIntent>(
    ProfileDetailDataState()
) {

    override suspend fun handleIntent(intent: ProfileDetailIntent) {
        when (intent) {
            is ProfileDetailIntent.Refresh -> {
                getUserById(intent.id)
            }

            is ProfileDetailIntent.SetSelectedPet -> {
                // Pet seçilirse yapılacak işlemler (detay sayfasına gitmek vs.)
                // Şimdilik boş bırakıyorum
            }

            is ProfileDetailIntent.SetSelectedPost -> {
                // Post seçilirse yapılacak işlemler
            }
        }
    }

    private fun getUserById(userId: Int) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = repository.getUserProfileById(userId)
            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    updateState {
                        copy(
                            userName = response.data.nickname ?: "",
                            userGender = response.data.gender ?: "",
                            userMail = response.data.email ?: "",
                            userBio = response.data.bio ?: "",
                            userAvatar = response.data.profileIcon ?: "",
                            userPets = response.data.pets,
                            userPosts = response.data.posts,
                            selectedPet = response.data.pets?.firstOrNull(),
                            selectedPost = response.data.posts?.firstOrNull()
                        )
                    }
                    updateUiState(UiState.Success(response.data, ""))
                }
            }
        }
    }
}