package com.wexec.sempati.feature.main.profile

import androidx.datastore.preferences.protobuf.LazyStringArrayList.emptyList
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.splash.SplashDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<ProfileDataState, ProfileIntent>(ProfileDataState()) {


    init {
        getMe()
    }

    override suspend fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.Refresh -> {
                getMe()
            }

            is ProfileIntent.SetSelectedPet -> TODO()
            is ProfileIntent.SetSelectedPost -> TODO()
            is ProfileIntent.SetUserAvatar -> TODO()
            is ProfileIntent.SetUserBio -> TODO()
            is ProfileIntent.SetUserName -> TODO()
            ProfileIntent.LogOut -> {
                dataStoreManager.clearAll()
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