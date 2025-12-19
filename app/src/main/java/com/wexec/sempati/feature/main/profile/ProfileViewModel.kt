package com.wexec.sempati.feature.main.profile

import androidx.datastore.preferences.protobuf.LazyStringArrayList.emptyList
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.feature.main.addpet.PetRepository
import com.wexec.sempati.feature.splash.SplashDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val petRepository: PetRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<ProfileDataState, ProfileIntent>(ProfileDataState()) {

    init {
        getMe()
    }

    override suspend fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.Refresh -> {
                getMe()
                updateState {
                    copy(
                        isRefreshAfterSuccessProcess = false
                    )
                }
            }

            is ProfileIntent.SetSelectedPet -> {

            }
            is ProfileIntent.SetSelectedPost -> TODO()
            is ProfileIntent.SetUserAvatar -> {
                updateState {
                    copy(
                        userAvatar = intent.userAvatar
                    )
                }
            }

            is ProfileIntent.SetUserBio -> {
                updateState {
                    copy(
                        userBio = intent.userBio
                    )
                }
            }

            is ProfileIntent.SetUserName -> {
                updateState {
                    copy(
                        userName = intent.userName
                    )
                }
            }
            ProfileIntent.LogOut -> {
                dataStoreManager.clearAll()
            }

            is ProfileIntent.PatchUser -> {
                patchUser(intent.patchUserRequest)
            }
        }

    }

    private fun patchUser(patchUserRequest: PatchUserRequest) {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = profileRepository.patchMe(patchUserRequest)
            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    updateUiState(UiState.Success(response.data, "Başarılı"))
                    delay(1000)
                    updateState {
                        copy(
                            isRefreshAfterSuccessProcess = true
                        )
                    }
                }
            }
        }
    }

    private fun getMe() {
        viewModelScope.launch {
            updateUiState(UiState.Loading)
            val response = profileRepository.getMe()
            when (response) {
                is BaseResponse.Error<*> -> {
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
                    updateUiState(UiState.Success(response.data, "Başarılı"))
                }
            }
        }
    }

}