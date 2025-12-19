package com.wexec.sempati.feature.main.map

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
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
import com.wexec.sempati.feature.main.map.component.VetBottomSheet
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state = viewModel.uiDataState.collectAsState().value
    val uiState = viewModel.uiState.collectAsState().value

    val cameraPositionState = rememberCameraPositionState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val permissionState = rememberPermissionState(android.Manifest.permission.ACCESS_FINE_LOCATION)
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val normalMarkerBitmap = remember {
        ContextCompat.getDrawable(context, R.drawable.marker)!!.toBitmap(64, 64)
    }
    val selectedMarkerBitmap = remember {
        ContextCompat.getDrawable(context, R.drawable.custom_marker_icon)!!.toBitmap(80, 80)
    }

    UiStateHandler(viewModel = viewModel, uiState = uiState, onSuccess = {}, onError = {})

    // LOGIC: Tab Seçimine Göre Veri Çekme
    LaunchedEffect(key1 = permissionState.status.isGranted, key2 = state.selectedTab) {
        val hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasLocationPermission) {
            permissionState.launchPermissionRequest()
            return@LaunchedEffect
        }

        // Konumu al
        val location = runCatching {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
        }.getOrNull()

        location?.let { loc ->
            // İlk açılışta veya konum değiştiğinde kamerayı odakla
            if (cameraPositionState.position.target.latitude == 0.0) {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(LatLng(loc.latitude, loc.longitude), 15f),
                    1000
                )
            }

            val currentTab = MapTab.entries[state.selectedTab]

            // 1. Durum: Google Servisi (Veteriner veya Pet Sitter)
            if (currentTab.googleType != null) {
                viewModel.onIntent(
                    MapIntent.LoadNearbyVets(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        type = currentTab.googleType
                    )
                )
            }
            // 2. Durum: Backend Post Servisi (Adoption, Lost, Caretaker)
            else if (currentTab.postType != null) {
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

    Box(modifier = Modifier.fillMaxSize()) {

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = permissionState.status.isGranted),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = false,
                zoomControlsEnabled = false
            )
        ) {
            if (permissionState.status.isGranted) {

                // 1. GOOGLE PLACE MARKERLARI (Vet & Pet Sitter)
                state.vets.forEach { vet ->
                    val isSelected =
                        state.selectedVet?.name.toString().lowercase() == vet.name.lowercase()
                    Marker(
                        state = MarkerState(
                            LatLng(
                                vet.geometry.location.lat,
                                vet.geometry.location.lng
                            )
                        ),
                        title = vet.name,
                        onClick = {
                            viewModel.onIntent(MapIntent.SelectVet(vet))
                            true
                        },
                        icon = BitmapDescriptorFactory.fromBitmap(
                            if (isSelected) selectedMarkerBitmap else normalMarkerBitmap
                        ),
                        zIndex = if (isSelected) 1f else 0f
                    )
                }

                state.posts?.let { it ->
                    it.forEach { post ->
                        // Not: Post modelinde latitude ve longitude fieldları olduğunu varsayıyorum
                        Marker(
                            state = MarkerState(
                                LatLng(
                                    post.latitude ?: 0.0,
                                    post.longitude ?: 0.0
                                )
                            ),
                            title = post.type, // veya post.name
                            onClick = {
                                // İstersen post detay için buraya action ekle
                                true
                            },
                            icon = BitmapDescriptorFactory.fromBitmap(normalMarkerBitmap)
                        )
                    }
                }
            }
        }

        // FİLTRE BADGE LİSTESİ
        LazyRow(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 16.dp, start = 8.dp, end = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(MapTab.entries) { index, tab ->
                val isSelected = state.selectedTab == index
                FilterBadge(
                    text = tab.label,
                    isSelected = isSelected,
                    onClick = {
                        viewModel.onIntent(MapIntent.OnTabSelected(index))
                    }
                )
            }
        }

        // VET BOTTOM SHEET
        state.selectedVet?.let { vet ->
            ModalBottomSheet(
                sheetState = sheetState,
                onDismissRequest = { viewModel.onIntent(MapIntent.SelectVet(null)) }
            ) {
                VetBottomSheet(
                    vet = vet,
                    onNavigate = {
                        val uri =
                            Uri.parse("google.navigation:q=${vet.geometry.location.lat},${vet.geometry.location.lng}")
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                uri
                            ).apply { setPackage("com.google.android.apps.maps") })
                    },
                    onDismiss = { viewModel.onIntent(MapIntent.SelectVet(null)) }
                )
            }
        }
    }
}

@Composable
fun FilterBadge(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borderColor = if (isSelected) Color.Transparent else Color.LightGray

    Box(
        modifier = Modifier
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}