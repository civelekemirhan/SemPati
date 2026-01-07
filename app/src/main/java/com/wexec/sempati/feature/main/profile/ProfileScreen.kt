package com.wexec.sempati.feature.main.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.feature.main.profile.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogoutClick: () -> Unit,
    onAddPet: () -> Unit,
    onPostClick: (Long?) -> Unit,
    onPetClick: (String) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiDataState = viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val globalUiViewModel = LocalGlobalUiViewModel.current
    val isProfileLoadingByGlobal = globalUiViewModel.isProfileLoading.collectAsStateWithLifecycle()
    var showEditSheet by remember { mutableStateOf(false) }
    val scrollState = rememberLazyGridState()

    val isCollapsed by remember {
        derivedStateOf {
            scrollState.firstVisibleItemIndex > 0 || scrollState.firstVisibleItemScrollOffset > 300
        }
    }

    val isRefreshing = uiState.value is UiState.Loading && !uiDataState.value.userName.isEmpty()

    LaunchedEffect(uiDataState.value.isRefreshAfterSuccessProcess) {
        if (uiDataState.value.isRefreshAfterSuccessProcess) {
            showEditSheet = false
            viewModel.onIntent(ProfileIntent.Refresh)
        }
    }

    LaunchedEffect(isProfileLoadingByGlobal.value) {
        if (isProfileLoadingByGlobal.value) {
            viewModel.onIntent(ProfileIntent.Refresh)
            globalUiViewModel.setProfileLoading(false)
        }
    }

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState.value,
        onSuccess = { success ->
            val successState = success as UiState.Success<*>
            if (successState.message == "BACK") {
                onLogoutClick()
            }
            if (successState.message == "İşlem Başarılı" && !uiDataState.value.isRefreshAfterSuccessProcess) {
                Toast.makeText(context, "İşlem Başarılı", Toast.LENGTH_SHORT).show()
                showEditSheet = false
            }
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            errorState.message?.let {
                Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
            }
        }
    )

    if (showEditSheet) {
        EditProfileBottomSheet(
            currentNickname = uiDataState.value.userName,
            currentIconName = uiDataState.value.userAvatar,
            currentBio = uiDataState.value.userBio,
            currentGender = uiDataState.value.userGender,
            onDismiss = { showEditSheet = false },
            onSaveProfile = { nickname, selectedIconName, bioText, selectedGender ->
                viewModel.onIntent(
                    ProfileIntent.PatchUser(
                        PatchUserRequest(
                            nickname = nickname,
                            bio = bioText,
                            gender = selectedGender,
                            profileIcon = selectedIconName
                        )
                    )
                )
            },
            onChangePassword = { currentPassword, newPassword ->
                viewModel.onIntent(
                    ProfileIntent.SetPassword(
                        currentPassword = currentPassword,
                        newPassword = newPassword
                    )
                )
            },
            onDeleteAccount = {
                viewModel.onIntent(ProfileIntent.DeleteUser)
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        AnimatedTopBar(
            isCollapsed = isCollapsed,
            userName = uiDataState.value.userName,
            userAvatar = uiDataState.value.userAvatar,
            onLogoutClick = {
                viewModel.onIntent(ProfileIntent.LogOut)
            },
            onAddPetClick = onAddPet
        )

        if (uiState.value is UiState.Loading && uiDataState.value.userName.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF00B894))
            }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.onIntent(ProfileIntent.Refresh) },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyVerticalGrid(
                    state = scrollState,
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 60.dp, bottom = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    item(span = { GridItemSpan(3) }) {
                        val iconSelector = UserIcon.entries
                            .find { it.displayName == uiDataState.value.userAvatar }
                            ?.iconResId ?: R.drawable.anonim

                        ProfileHeaderExpanded(
                            avatarUrl = iconSelector,
                            name = uiDataState.value.userName,
                            bio = uiDataState.value.userBio,
                            postCount = uiDataState.value.userPosts?.size ?: 0,
                            petCount = uiDataState.value.userPets?.size ?: 0,
                            onEditClick = { showEditSheet = true }
                        )
                    }

                    if (!uiDataState.value.userPets.isNullOrEmpty()) {
                        item(span = { GridItemSpan(3) }) {
                            Column {
                                PaddingTitle(text = "Evcil Hayvanlarım")
                                PetsLazyRow(
                                    pets = uiDataState.value.userPets!!,
                                    onPetClick = onPetClick
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }
                    }

                    item(span = { GridItemSpan(3) }) {
                        PaddingTitle(text = "Gönderiler")
                    }

                    if (!uiDataState.value.userPosts.isNullOrEmpty()) {
                        items(uiDataState.value.userPosts!!) { post ->
                            PostGridItem(post, onPostClick)
                        }
                    } else {
                        item(span = { GridItemSpan(3) }) {
                            EmptyPostsState()
                        }
                    }
                }
            }
        }
    }
}