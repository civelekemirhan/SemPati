package com.wexec.sempati.feature.main.profile

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.wexec.sempati.R
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.core.common.model.PetDto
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
    var showQrDialog by remember { mutableStateOf(false) }

    val scrollState = rememberLazyGridState()
    val blurAmount by animateDpAsState(
        targetValue = if (showQrDialog) 10.dp else 0.dp,
        label = "blur"
    )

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(blurAmount)
        ) {
            AnimatedTopBar(
                isCollapsed = isCollapsed,
                userName = uiDataState.value.userName,
                userAvatar = uiDataState.value.userAvatar,
                onLogoutClick = {
                    viewModel.onIntent(ProfileIntent.LogOut)
                },
                onAddPetClick = null,
                onQrClick = { showQrDialog = true }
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

                        item(span = { GridItemSpan(3) }) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                PaddingTitle(text = "Evcil Hayvanlarım")

                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {

                                    item {
                                        AddPetItem(onClick = onAddPet)
                                    }

                                    val pets = uiDataState.value.userPets
                                    if (!pets.isNullOrEmpty()) {
                                        items(pets) { pet ->
                                            PetItem(pet = pet, onPetClick = onPetClick)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(20.dp))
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

        if (showQrDialog) {
            val deepLink = "sempati://profile/${uiDataState.value.userId}"
            val qrPainter = rememberQrBitmapPainter(content = deepLink)

            Dialog(
                onDismissRequest = { showQrDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(16.dp),
                        modifier = Modifier
                            .padding(32.dp)
                            .fillMaxWidth(0.9f)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Kapat",
                                    modifier = Modifier.clickable { showQrDialog = false },
                                    tint = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "@${uiDataState.value.userName}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            Text(
                                text = "Sempati Kartvizit",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            if (qrPainter != null) {
                                Image(
                                    painter = qrPainter,
                                    contentDescription = "Profil QR Kodu",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(250.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
                                        .padding(10.dp)
                                )
                            } else {
                                CircularProgressIndicator()
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "Bu QR kodu okutarak arkadaşlarınızın sizi bulmasını sağlayın.",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun AddPetItem(onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(Color(0xFFF5F5F5))
                .clickable { onClick() }
                .border(1.dp, Color.LightGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Ekle",
                tint = Color(0xFF964880),
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Hayvan Ekle",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
    }
}

@Composable
fun PetItem(pet: PetDto, onPetClick: (String) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onPetClick(pet.id.toString()) }
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .border(1.dp, Color(0xFFE0E0E0), CircleShape), // İnce gri çerçeve
            contentAlignment = Alignment.Center
        ) {
            if (!pet.profilePictureUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(pet.profilePictureUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = pet.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.anonim),
                    contentDescription = pet.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = pet.name ?: "",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(70.dp) // Metin taşmasın diye genişlik sınırı
        )
    }
}

@Composable
fun rememberQrBitmapPainter(content: String, size: Int = 512): BitmapPainter? {
    val bitmap = remember(content) {
        try {
            val bitMatrix: BitMatrix = MultiFormatWriter().encode(
                content, BarcodeFormat.QR_CODE, size, size
            )
            val w = bitMatrix.width
            val h = bitMatrix.height
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
            for (x in 0 until w) {
                for (y in 0 until h) {
                    bmp.setPixel(
                        x,
                        y,
                        if (bitMatrix.get(
                                x,
                                y
                            )
                        ) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                    )
                }
            }
            bmp
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    return bitmap?.let { BitmapPainter(it.asImageBitmap()) }
}