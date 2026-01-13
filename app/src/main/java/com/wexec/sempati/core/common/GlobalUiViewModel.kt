package com.wexec.sempati.core.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.feature.main.chat.ChatRepository
import com.wexec.sempati.navigation.util.ChatDetailRoute
import com.wexec.sempati.navigation.util.ProfileDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class GlobalUiViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    networkConnectivityObserver: NetworkConnectivityObserver
) : ViewModel() {

    private val _pendingChatDeepLink = MutableStateFlow<ChatDetailRoute?>(null)
    val pendingChatDeepLink = _pendingChatDeepLink.asStateFlow()

    fun setPendingDeepLink(route: ChatDetailRoute) {
        _pendingChatDeepLink.value = route
    }

    fun clearPendingDeepLink() {
        _pendingChatDeepLink.value = null
    }

    private val _pendingProfileDeepLink = MutableStateFlow<ProfileDetailRoute?>(null)
    val pendingProfileDeepLink = _pendingProfileDeepLink.asStateFlow()

    fun setPendingProfileDeepLink(route: ProfileDetailRoute) {
        _pendingProfileDeepLink.value = route
    }

    fun clearPendingProfileDeepLink() {
        _pendingProfileDeepLink.value = null
    }
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    private val _isAddPetLoading = MutableStateFlow(false)
    val isAddPetLoading = _isAddPetLoading.asStateFlow()

    private var _isProfileLoading = MutableStateFlow(false)
    val isProfileLoading = _isProfileLoading.asStateFlow()

    fun setProfileLoading(value: Boolean) {
        _isProfileLoading.value = value
    }

    private val _isAddPostLoading = MutableStateFlow(false)
    val isAddPostLoading = _isAddPostLoading.asStateFlow()

    fun setAddPostLoading(value: Boolean) {
        _isAddPostLoading.value = value
    }

    private val _isDiscoveryLoading = MutableStateFlow(false)
    val isDiscoveryLoading = _isDiscoveryLoading.asStateFlow()


    fun setDiscoveryLoading(value: Boolean) {
        _isDiscoveryLoading.value = value
    }

    private val _isCommentsLoading = MutableStateFlow(false)
    val isCommentsLoading = _isCommentsLoading.asStateFlow()

    private val _isNotificationsLoading = MutableStateFlow(false)
    val isNotificationsLoading = _isNotificationsLoading.asStateFlow()

    private val _isSearchLoading = MutableStateFlow(false)
    val isSearchLoading = _isSearchLoading.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    private val _isMapLoading = MutableStateFlow(false)
    val isMapLoading = _isMapLoading.asStateFlow()


    val isConnected = networkConnectivityObserver.isConnected
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )



    fun showLoading() {
        _isLoading.value = true
    }

    fun hideLoading() {
        _isLoading.value = false
    }

    fun connectSocket() {
        chatRepository.connect()
    }

    fun disconnectSocket() {
        chatRepository.disconnect()
    }

    override fun onCleared() {
        super.onCleared()
        disconnectSocket()
    }
}