package com.wexec.sempati.feature.main.map

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.wexec.sempati.R
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.core.common_ui.VideoPlayer
import com.wexec.sempati.feature.main.map.component.VetBottomSheet
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onClickUserName: (Int) -> Unit,
    onContact: (Int, String, String) -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state = viewModel.uiDataState.collectAsState().value
    val uiState = viewModel.uiState.collectAsState().value

    val cameraPositionState = rememberCameraPositionState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    val permissionState = rememberPermissionState(android.Manifest.permission.ACCESS_FINE_LOCATION)
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var showSearchDialog by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    val normalMarkerBitmap = remember {
        ContextCompat.getDrawable(context, R.drawable.marker)!!.toBitmap(80, 80)
    }
    val selectedMarkerBitmap = remember {
        ContextCompat.getDrawable(context, R.drawable.custom_marker_icon)!!.toBitmap(110, 110)
    }

    val appPrimaryColor = Color(0xFF964880)

    UiStateHandler(viewModel = viewModel, uiState = uiState, onSuccess = {}, onError = {})

    fun centerOnUser() {
        // Eğer arama aktifse, önce aramayı temizle (Bu LaunchedEffect'i tetikler ve GPS'e gider)
        if (state.searchedLocation != null) {
            viewModel.onIntent(MapIntent.ClearSearch)
        } else {
            // Arama zaten yoksa manuel olarak GPS'e git
            scope.launch {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    val location =
                        fusedLocationClient.getCurrentLocation(
                            Priority.PRIORITY_HIGH_ACCURACY,
                            null
                        )
                            .await()
                    location?.let {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(
                                LatLng(it.latitude, it.longitude),
                                15f
                            ),
                            1000
                        )
                    }
                } else {
                    permissionState.launchPermissionRequest()
                }
            }
        }
    }

    // 🔥 KAMERA VE DATA YÖNETİMİ
    LaunchedEffect(
        key1 = permissionState.status.isGranted,
        key2 = state.selectedTab,
        key3 = state.searchedLocation
    ) {
        // 1. DURUM: Arama yapıldıysa o konuma git
        if (state.searchedLocation != null) {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(state.searchedLocation, 14f),
                1000
            )
        }
        // 2. DURUM: Arama yoksa GPS konumunu kullan (Normal Mod)
        else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                permissionState.launchPermissionRequest()
                return@LaunchedEffect
            }

            val location = runCatching {
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .await()
            }.getOrNull()

            location?.let { loc ->
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(LatLng(loc.latitude, loc.longitude), 15f),
                    1000
                )

                val currentTab = MapTab.entries[state.selectedTab]
                if (currentTab.googleType != null) {
                    viewModel.onIntent(
                        MapIntent.LoadNearbyVets(loc.latitude, loc.longitude, currentTab.googleType)
                    )
                } else if (currentTab.postType != null) {
                    viewModel.onIntent(
                        MapIntent.LoadNearbyPetsPost(
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            distance = 10,
                            type = currentTab.postType,
                            page = 0,
                            size = 20
                        )
                    )
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = permissionState.status.isGranted),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = false, zoomControlsEnabled = false, compassEnabled = false
            ),
            onMapClick = {
                viewModel.onIntent(MapIntent.SelectVet(null))
                viewModel.onIntent(MapIntent.SelectPost(null))
            }) {
            if (permissionState.status.isGranted || state.searchedLocation != null) {

                state.vets.forEach { vet ->
                    val isSelected =
                        state.selectedVet?.name.toString().lowercase() == vet.name.lowercase()
                    Marker(
                        state = MarkerState(
                            LatLng(
                                vet.geometry.location.lat,
                                vet.geometry.location.lng
                            )
                        ), title = vet.name, onClick = {
                            viewModel.onIntent(MapIntent.SelectVet(vet))
                            true
                        }, icon = BitmapDescriptorFactory.fromBitmap(
                            if (isSelected) selectedMarkerBitmap else normalMarkerBitmap
                        ), zIndex = if (isSelected) 10f else 1f
                    )
                }

                state.posts?.forEach { post ->
                    val isSelected = state.selectedPost?.id == post.id
                    Marker(
                        state = MarkerState(LatLng(post.latitude ?: 0.0, post.longitude ?: 0.0)),
                        title = post.type,
                        onClick = {
                            viewModel.onIntent(MapIntent.SelectPost(post))
                            true
                        },
                        icon = BitmapDescriptorFactory.fromBitmap(
                            if (isSelected) selectedMarkerBitmap else normalMarkerBitmap
                        ),
                        zIndex = if (isSelected) 10f else 1f
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 16.dp, start = 8.dp, end = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(MapTab.entries) { index, tab ->
                FilterBadge(
                    text = tab.label,
                    isSelected = state.selectedTab == index,
                    onClick = { viewModel.onIntent(MapIntent.OnTabSelected(index)) })
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 40.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val isSearchActive = state.searchedLocation != null

            FloatingActionButton(
                onClick = {
                    if (isSearchActive) {
                        viewModel.onIntent(MapIntent.ClearSearch) // İptal et ve GPS'e dön
                        searchText = ""
                    } else {
                        showSearchDialog = true // Dialog aç
                    }
                },
                containerColor = if (isSearchActive) Color.Red else MaterialTheme.colorScheme.surface,
                contentColor = if (isSearchActive) Color.White else appPrimaryColor,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (isSearchActive) "Aramayı Temizle" else "Konum Ara"
                )
            }

            FloatingActionButton(
                onClick = { centerOnUser() },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Konumuma Git")
            }
        }

        if (showSearchDialog) {
            AlertDialog(
                onDismissRequest = { showSearchDialog = false },
                title = {
                    Text(
                        text = "Konum Ara",
                        fontWeight = FontWeight.Bold,
                        color = appPrimaryColor
                    )
                },
                text = {
                    Column {
                        Text(
                            "İlanları veya veterinerleri görmek istediğiniz İl/İlçe bilgisini giriniz.",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            placeholder = { Text("Örn: Kadıköy, İstanbul") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                if (searchText.isNotBlank()) {
                                    viewModel.onIntent(MapIntent.SearchLocation(searchText))
                                    showSearchDialog = false
                                }
                            }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = appPrimaryColor,
                                cursorColor = appPrimaryColor
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (searchText.isNotBlank()) {
                                viewModel.onIntent(MapIntent.SearchLocation(searchText))
                                showSearchDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = appPrimaryColor)
                    ) {
                        Text("Ara")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSearchDialog = false }) {
                        Text("İptal", color = Color.Gray)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }

        state.selectedVet?.let { vet ->
            ModalBottomSheet(
                sheetState = sheetState,
                onDismissRequest = { viewModel.onIntent(MapIntent.SelectVet(null)) },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                VetBottomSheet(vet = vet, onNavigate = {
                    openNavigation(
                        context,
                        vet.geometry.location.lat,
                        vet.geometry.location.lng
                    )
                }, onDismiss = { viewModel.onIntent(MapIntent.SelectVet(null)) })
            }
        }

        state.selectedPost?.let { post ->
            ModalBottomSheet(
                sheetState = sheetState,
                onDismissRequest = { viewModel.onIntent(MapIntent.SelectPost(null)) },
                containerColor = MaterialTheme.colorScheme.surface,
                dragHandle = null
            ) {
                PostDetailBottomSheet(
                    post = post,
                    onDismiss = { viewModel.onIntent(MapIntent.SelectPost(null)) },
                    onNavigate = {
                        openNavigation(context, post.latitude ?: 0.0, post.longitude ?: 0.0)
                    },
                    onClickUserName = { userId ->
                        onClickUserName(userId)
                    },
                    onContact = { userId, userName, userIcon ->
                        onContact(userId, userName, userIcon)
                    })
            }
        }
    }
}

@Composable
fun PostDetailBottomSheet(
    post: PostItem,
    onDismiss: () -> Unit,
    onNavigate: () -> Unit,
    onClickUserName: (Int) -> Unit,
    onContact: (Int, String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val postName = when (post.type) {
                "LOST" -> "KAYIP"
                "ADOPTION" -> "YUVA"
                "CARETAKER" -> "BAKICI"
                else -> {
                    ""
                }
            }
            Text(
                text = postName ?: "İlan Detayı",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .background(Color.LightGray.copy(alpha = 0.2f), CircleShape)
                    .size(32.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Kapat",
                    modifier = Modifier.padding(4.dp)
                )
            }
        }

        Divider(color = Color.LightGray.copy(0.3f))

        val mediaUrl = post.mediaUrls?.firstOrNull()

        if (mediaUrl != null) {
            val isVideo = mediaUrl.lowercase().endsWith(".mp4") ||
                    mediaUrl.lowercase().endsWith(".mov") ||
                    mediaUrl.lowercase().contains("video")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color.Black)
            ) {
                if (isVideo) {
                    VideoPlayer(
                        uri = Uri.parse(mediaUrl),
                        shouldPlay = true,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = "Post Media",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (post.user?.profileIcon != null) {
                        val iconSelector: Int =
                            UserIcon.entries.find { it.displayName == post.user?.profileIcon }?.iconResId
                                ?: R.drawable.anonim
                        Image(
                            painter = painterResource(iconSelector),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = post.user?.nickname?.take(1)?.uppercase() ?: "?",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.clickable(
                        onClick = {
                            post.user?.id?.let { it ->
                                onClickUserName(it.toInt())
                            }
                        })
                ) {
                    Text(
                        text = post.user?.nickname ?: "Anonim Kullanıcı",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = post.createdAt ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.description ?: "Açıklama bulunmuyor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onNavigate,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Directions,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yol Tarifi")
                }

                Button(
                    onClick = {
                        post.user?.let { it ->
                            it.id?.let { id ->
                                onContact(id.toInt(), it.nickname ?: "", it.profileIcon ?: "ICON")
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Message,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("İletişim")
                }
            }
        }
    }
}

fun openNavigation(context: android.content.Context, lat: Double, lng: Double) {
    val uri = Uri.parse("google.navigation:q=$lat,$lng")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")
            )
        )
    }
}

@Composable
fun FilterBadge(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor =
        if (isSelected) Color(0xFF964880) else Color.White
    val contentColor =
        if (isSelected) Color.White else Color.Black
    val borderColor = if (isSelected) Color.Transparent else Color.LightGray

    Box(
        modifier = Modifier
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}