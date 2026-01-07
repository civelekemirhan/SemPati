package com.wexec.sempati.core.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.feature.main.chat.ChatRepository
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

    // Çıkış yaparken (Logout) çağırırsın
    fun disconnectSocket() {
        chatRepository.disconnect()
    }

    override fun onCleared() {
        super.onCleared()
        // 3. Uygulama tamamen kapandığında (MainActivity öldüğünde) bağlantıyı kes
        disconnectSocket()
    }
}