package com.wexec.sempati.feature.main.profile

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiState.*
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.PatchUserPassword
import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.feature.auth.repository.AuthRepository
import com.wexec.sempati.feature.main.addpet.PetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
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
                viewModelScope.launch {
                    updateUiState(UiState.Loading)
                    val response = authRepository.deleteFcmToken()
                    when (response) {
                        is BaseResponse.Error -> {
                            errorHandling(response.error)
                        }

                        is BaseResponse.Success -> {
                            updateUiState(Success(response.data, "BACK"))
                            dataStoreManager.clearAll()
                        }
                    }
                }
            }

            is ProfileIntent.PatchUser -> {
                patchUser(intent.patchUserRequest)
            }

            ProfileIntent.DeleteUser -> {
                deleteUser()
            }

            is ProfileIntent.SetPassword -> {
                changePassword(
                    PatchUserPassword(
                        intent.currentPassword,
                        intent.newPassword
                    )
                )
            }
        }

    }

    private fun changePassword(patchUserPassword: PatchUserPassword) {
        viewModelScope.launch {
            updateUiState(Loading)
            val response = profileRepository.updateUserPassword(patchUserPassword)
            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    updateUiState(Success(response.data, "İşlem Başarılı"))
                }
            }
        }
    }

    private fun deleteUser() {
        viewModelScope.launch {
            updateUiState(Loading)
            val response = profileRepository.deleteAccount()
            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    updateUiState(Success(response.data, "BACK"))
                    dataStoreManager.clearAll()
                }
            }
        }
    }

    private fun patchUser(patchUserRequest: PatchUserRequest) {
        viewModelScope.launch {
            updateUiState(Loading)
            val response = profileRepository.patchMe(patchUserRequest)
            when (response) {
                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }

                is BaseResponse.Success -> {
                    updateUiState(Success(response.data, "İşlem Başarılı"))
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
                            userId = response.data.id?.toInt() ?: 0,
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