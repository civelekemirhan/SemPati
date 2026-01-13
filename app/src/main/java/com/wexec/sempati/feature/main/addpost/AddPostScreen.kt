package com.wexec.sempati.feature.main.addpost

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.LocationManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import com.google.android.gms.location.LocationServices
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.core.common.model.PostResponseDto
import com.wexec.sempati.core.common.util.LostPostPdfGenerator
import com.wexec.sempati.core.common_ui.VideoPlayer
import com.wexec.sempati.feature.main.discovery.component.data.Post
import com.wexec.sempati.ui.theme.FormBorderColor
import com.wexec.sempati.ui.theme.FormContainerColor
import com.wexec.sempati.ui.theme.InputBackgroundColor
import com.wexec.sempati.ui.theme.PrimaryColor
import com.wexec.sempati.ui.theme.SurfaceColor
import com.wexec.sempati.ui.theme.TextPrimary
import com.wexec.sempati.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddPostScreen(
    navController: NavController,
    viewModel: AddPostViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val state by viewModel.uiDataState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val onIntent: (AddPostIntent) -> Unit = remember { viewModel::onIntent }
    val context = LocalContext.current
    val globalUiViewModel = LocalGlobalUiViewModel.current
    val isAddPostScreenRefreshByGlobal =
        globalUiViewModel.isAddPostLoading.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    var showPdfDialog by remember { mutableStateOf(false) }
    var showSafetyDialog by remember { mutableStateOf(false) } // Bakıcı Güvenlik
    var showLocationWarningDialog by remember { mutableStateOf(false) } // Opsiyonel

    var createdPostData by remember { mutableStateOf<PostResponseDto?>(null) }
    var selectedPetsSnapshot by remember { mutableStateOf<List<PetDto>>(emptyList()) }
    var isDescriptionFocused by remember { mutableStateOf(false) }
    var videoUriToPlay by remember { mutableStateOf<Uri?>(null) }

    val locationManager = remember {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val fetchLocation = { onComplete: (() -> Unit)? ->
        try {
            fusedLocationClient.lastLocation.addOnCompleteListener { task ->
                if (task.isSuccessful && task.result != null) {
                    val location = task.result
                    onIntent(
                        AddPostIntent.SetLocation(
                            location.latitude.toString(),
                            location.longitude.toString()
                        )
                    )
                }
                onComplete?.invoke()
            }
        } catch (e: SecurityException) {
            onComplete?.invoke()
        }
    }

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState,
        onSuccess = { success ->
            success as UiState.Success<*>
            if (!success.message.isNullOrEmpty()) {
                Toast.makeText(context, success.message, Toast.LENGTH_SHORT).show()

                if (success.data is PostResponseDto) {
                    val postData = success.data as PostResponseDto
                    createdPostData = postData
                    if (postData.type == Post.PostType.STANDART_POST.type) {
                        finishAndNavigate(globalUiViewModel, navController)
                    } else {
                        showPdfDialog = true
                    }
                } else {
                    finishAndNavigate(globalUiViewModel, navController)
                }
            }
        },
        onError = { error ->
            val err = error as UiState.Error<*>

            when (err.code) {
                999 -> showSafetyDialog = true
                else -> {
                    Toast.makeText(context, err.message.toString(), Toast.LENGTH_LONG).show()

                    if (err.message.toString().contains("konum", ignoreCase = true)) {
                        val isGpsEnabled =
                            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

                        if (!isGpsEnabled) {
                            Toast.makeText(
                                context,
                                "İpucu: Konum servisiniz (GPS) kapalı.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            fetchLocation(null)
                        }
                    }
                }
            }
        }
    )

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = object : ActivityResultContracts.GetMultipleContents() {
            override fun createIntent(context: Context, input: String): Intent {
                return super.createIntent(context, input).apply {
                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
                }
            }
        }
    ) { uris ->
        if (uris.isNotEmpty()) {
            val currentCount = state.selectedMediaUris.size
            if (currentCount + uris.size > 3) {
                Toast.makeText(context, "En fazla 3 medya seçebilirsiniz.", Toast.LENGTH_LONG)
                    .show()
                return@rememberLauncherForActivityResult
            }

            val validMediaUris = mutableListOf<Uri>()
            var hasLongVideo = false
            var hasLargeVideo = false
            val maxSizeBytes = (6.5 * 1024 * 1024).toLong()

            uris.forEach { uri ->
                val type = context.contentResolver.getType(uri)
                if (type?.startsWith("video/") == true) {
                    var fileSize: Long = 0
                    context.contentResolver.query(uri, null, null, null, null)?.use {
                        val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                        if (it.moveToFirst()) fileSize = it.getLong(sizeIndex)
                    }
                    if (fileSize > maxSizeBytes) {
                        hasLargeVideo = true
                    } else {
                        val retriever = MediaMetadataRetriever()
                        try {
                            retriever.setDataSource(context, uri)
                            val time =
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                            if ((time?.toLongOrNull() ?: 0L) > 30000) hasLongVideo =
                                true else validMediaUris.add(uri)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            retriever.release()
                        }
                    }
                } else {
                    validMediaUris.add(uri)
                }
            }
            if (hasLargeVideo) Toast.makeText(
                context,
                "Max 6MB video yüklenebilir.",
                Toast.LENGTH_LONG
            ).show()
            if (hasLongVideo) Toast.makeText(
                context,
                "30 saniyeden uzun videolar eklenemez.",
                Toast.LENGTH_LONG
            ).show()
            if (validMediaUris.isNotEmpty()) onIntent(
                AddPostIntent.ProcessMedia(
                    context,
                    validMediaUris
                )
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.any { it.value }
        onIntent(AddPostIntent.SetLocationPermission(granted))
        if (granted) fetchLocation(null)
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fetchLocation(null)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // --- PDF DIALOG ---
    if (showPdfDialog && createdPostData != null) {
        val postType = createdPostData?.type
        val dialogTitle =
            if (postType == Post.PostType.LOST_POST.type) "Kayıp İlanı Afişi" else "İlan Afişi"

        AlertDialog(
            onDismissRequest = {
                showPdfDialog = false; finishAndNavigate(
                globalUiViewModel,
                navController
            )
            },
            icon = { Icon(Icons.Default.Description, null, tint = PrimaryColor) },
            title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "İlanınız oluştu. PDF afişi indirmek ister misiniz?",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPdfDialog = false
                        scope.launch(Dispatchers.IO) {
                            val postData = createdPostData!!
                            val myId = postData.user?.id ?: 0
                            val myName = postData.user?.nickname ?: "Kullanıcı"
                            val myIcon = postData.user?.profileIcon ?: "ICON"
                            val encodedName = try {
                                URLEncoder.encode(myName, StandardCharsets.UTF_8.toString())
                            } catch (e: Exception) {
                                myName
                            }
                            val encodedIcon = try {
                                URLEncoder.encode(myIcon, StandardCharsets.UTF_8.toString())
                            } catch (e: Exception) {
                                "def"
                            }
                            val petProfileBitmaps = mutableListOf<Bitmap>()
                            selectedPetsSnapshot.take(4).forEach { pet ->
                                pet.profilePictureUrl?.let { url ->
                                    getBitmapFromUrl(url)?.let { petProfileBitmaps.add(it) }
                                }
                            }

                            LostPostPdfGenerator.createAndSavePdf(
                                context = context,
                                title = if (postData.type == Post.PostType.LOST_POST.type) "KAYIP ARANIYOR" else "SEMPATİ İLANI",
                                postType = postData.type ?: "LOST_POST",
                                themeColor = android.graphics.Color.RED,
                                pets = selectedPetsSnapshot,
                                description = state.description,
                                petImageBitmap = petProfileBitmaps.firstOrNull(),
                                petProfileBitmaps = petProfileBitmaps,
                                postLink = "sempati://chat/$myId/$encodedName/$encodedIcon",
                                downloadLink = "https://sempati-backend.azurewebsites.net"
                            )
                            withContext(Dispatchers.Main) {
                                finishAndNavigate(
                                    globalUiViewModel,
                                    navController
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                ) { Text("Evet, İndir") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPdfDialog = false; finishAndNavigate(
                    globalUiViewModel,
                    navController
                )
                }) { Text("Hayır") }
            },
            containerColor = Color.White
        )
    }

    if (showSafetyDialog) {
        AlertDialog(
            onDismissRequest = { showSafetyDialog = false },
            icon = { Icon(Icons.Default.Security, null, tint = Color(0xFFFFA502)) },
            title = { Text("Güvenlik Uyarısı", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Evde olmayacağınızı belirten bir ilan paylaşıyorsunuz.\n\nHırsızlık riskine karşı, nokta atışı konum paylaşmak yerine il/ilçe yazmanızı öneririz.\n\nNe yapmak istersiniz?",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(onClick = {
                    showSafetyDialog = false
                    onIntent(AddPostIntent.ClearLocationAndCreatePost)
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                    Text(
                        "Konumu Kaldır ve Paylaş"
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSafetyDialog = false
                        onIntent(AddPostIntent.ConfirmCreatePost)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) { Text("Konumlu Paylaş (Riskli)") }
            },
            containerColor = Color.White
        )
    }

    LaunchedEffect(isImeVisible, isDescriptionFocused) {
        if (isImeVisible && isDescriptionFocused) {
            val lastIndex = listState.layoutInfo.totalItemsCount - 1
            if (lastIndex >= 0) listState.animateScrollToItem(lastIndex)
        } else if (!isImeVisible && !isDescriptionFocused) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(isAddPostScreenRefreshByGlobal.value) {
        if (isAddPostScreenRefreshByGlobal.value) {
            viewModel.onIntent(AddPostIntent.Refresh)
            globalUiViewModel.setProfileLoading(false)
        }
    }

    if (videoUriToPlay != null) {
        Dialog(onDismissRequest = { videoUriToPlay = null }) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
            ) {
                VideoPlayer(uri = videoUriToPlay!!)
                IconButton(
                    onClick = { videoUriToPlay = null },
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) { Icon(Icons.Default.Close, null, tint = Color.White) }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            AddPostTopBar(
                navController = navController,
                canShare = state.selectedMediaUris.isNotEmpty() && state.description.isNotEmpty(),
                onShare = {
                    selectedPetsSnapshot = state.selectedAnimals

                    val isGpsEnabled =
                        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

                    if (isGpsEnabled) {
                        fetchLocation {
                            onIntent(AddPostIntent.CreatePost)
                        }
                    } else {
                        onIntent(AddPostIntent.ClearLocation)
                        onIntent(AddPostIntent.CreatePost)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
        ) {
            item {
                MediaPreviewArea(
                    selectedMediaUris = state.selectedMediaUris,
                    onIntent = onIntent,
                    onAddClick = {
                        // MAX 3 KONTROLÜ
                        if (state.selectedMediaUris.size >= 3) {
                            Toast.makeText(
                                context,
                                "Maksimum 3 medya seçebilirsiniz.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            mediaPickerLauncher.launch("*/*")
                        }
                    },
                    onMediaClick = { uri, isVideo -> if (isVideo) videoUriToPlay = uri }
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
            item { PostTypeSelectionSection(state.selectedPostType, onIntent) }
            item { Spacer(Modifier.height(20.dp)) }
            item {
                MultiAnimalSelectionSection(state.pets, state.selectedAnimals) {
                    onIntent(
                        AddPostIntent.ToggleAnimal(it)
                    )
                }
            }
            if (state.selectedPostType != Post.PostType.STANDART_POST && state.selectedAnimals.isNotEmpty()) {
                item { Spacer(Modifier.height(16.dp)) }
                items(state.selectedAnimals) { pet ->
                    AnimalFormCard(
                        pet,
                        state.selectedPostType,
                        state,
                        onIntent
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
            item {
                Text(
                    "Açıklama",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                DescriptionInput(state.description, onIntent) { isDescriptionFocused = it }
            }
            item { Spacer(Modifier.height(300.dp)) }
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPostTopBar(navController: NavController, canShare: Boolean, onShare: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                "Yeni Paylaşım",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )
        },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    "Kapat",
                    tint = TextPrimary
                )
            }
        },
        actions = {
            TextButton(onClick = onShare, enabled = canShare) {
                Text(
                    "Paylaş",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (canShare) PrimaryColor else Color.LightGray
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun MediaPreviewArea(
    selectedMediaUris: List<Uri>,
    onIntent: (AddPostIntent) -> Unit,
    onAddClick: () -> Unit,
    onMediaClick: (Uri, Boolean) -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Medya (Resim & Video)",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(110.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp))
                        .clickable { onAddClick() }, contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Add,
                            "Ekle",
                            tint = PrimaryColor,
                            modifier = Modifier.size(28.dp)
                        ); Text(
                        "Ekle",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Bold
                    )
                    }
                }
            }
            items(selectedMediaUris) { uri ->
                val type = context.contentResolver.getType(uri)
                val isVideo = type?.startsWith("video/") == true
                Box(
                    modifier = Modifier
                        .width(110.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                        .clickable { onMediaClick(uri, isVideo) }) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(uri)
                            .decoderFactory(VideoFrameDecoder.Factory()).crossfade(true).build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isVideo) Box(
                        Modifier.fillMaxSize(),
                        Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.PlayCircle,
                            "Video",
                            tint = Color.White.copy(0.8f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(0.6f))
                            .clickable { onIntent(AddPostIntent.RemoveMedia(uri)) },
                        Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            "Sil",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiAnimalSelectionSection(
    pets: List<PetDto>,
    selectedAnimals: List<PetDto>,
    onToggleAnimal: (PetDto) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Etiketlenen Dostlar",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = false,
                    onClick = { showDialog = true },
                    label = { Text("Etiketle", fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Default.Add, null, Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = PrimaryColor.copy(0.1f),
                        labelColor = PrimaryColor,
                        iconColor = PrimaryColor
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = Color.Transparent,
                        enabled = true,
                        selected = false
                    )
                )
            }
            items(selectedAnimals) { pet ->
                FilterChip(
                    selected = true,
                    onClick = { onToggleAnimal(pet) },
                    label = { Text(pet.name ?: "") },
                    trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryColor,
                        selectedLabelColor = Color.White,
                        selectedTrailingIconColor = Color.White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = Color.Transparent,
                        enabled = true,
                        selected = true
                    )
                )
            }
        }
    }
    if (showDialog) {
        if (pets.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Dostlarını Seç", fontWeight = FontWeight.Bold) },
                text = {
                    LazyColumn(Modifier.heightIn(max = 300.dp)) {
                        items(pets) { pet ->
                            val isSelected = selectedAnimals.any { it.id == pet.id }; Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onToggleAnimal(pet) }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleAnimal(pet) },
                                colors = CheckboxDefaults.colors(checkedColor = PrimaryColor)
                            ); Spacer(Modifier.width(8.dp)); Text(
                            pet.name ?: "",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text(
                            "Tamam",
                            color = PrimaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                containerColor = Color.White
            )
        } else {
            Toast.makeText(context, "Etiketlenecek dost bulunamadı", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun PostTypeSelectionSection(selectedPostType: Post.PostType, onIntent: (AddPostIntent) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            "Gönderi Türü",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary
        ); Spacer(Modifier.height(8.dp))
        var expanded by remember { mutableStateOf(false) }
        Box(Modifier.fillMaxWidth()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(InputBackgroundColor)
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    selectedPostType.label,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                ); Icon(Icons.Default.ArrowDropDown, null, tint = TextSecondary)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                Modifier.background(Color.White)
            ) {
                Post.PostType.entries.forEach { type ->
                    DropdownMenuItem(text = {
                        Text(
                            type.label,
                            color = if (type == selectedPostType) PrimaryColor else TextPrimary,
                            fontWeight = if (type == selectedPostType) FontWeight.Bold else FontWeight.Normal
                        )
                    }, onClick = { onIntent(AddPostIntent.SetPostType(type)); expanded = false })
                }
            }
        }
    }
}

@Composable
fun AnimalFormCard(
    pet: PetDto,
    postType: Post.PostType,
    state: AddPostDataState,
    onIntent: (AddPostIntent) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(FormContainerColor, RoundedCornerShape(12.dp))
            .border(1.dp, FormBorderColor, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Pets,
                null,
                tint = PrimaryColor,
                modifier = Modifier.size(18.dp)
            ); Spacer(Modifier.width(8.dp)); Text(
            "${pet.name} Detayları",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryColor
        )
        }
        Spacer(Modifier.height(12.dp))
        when (postType) {
            Post.PostType.LOST_POST -> LostPostForm(
                pet.name ?: "",
                state,
                onIntent
            ); Post.PostType.ADOPTION_POST -> AdoptionPostForm(pet); Post.PostType.CARETAKER_REQUEST -> CaretakerPostForm(
            pet.name ?: "",
            onIntent
        ); else -> {}
        }
    }
}

@Composable
fun LostPostForm(animalName: String, state: AddPostDataState, onIntent: (AddPostIntent) -> Unit) {
    ModernTextField(animalName, {}, "Hayvan Adı", readOnly = true)
}

@Composable
fun AdoptionPostForm(pet: PetDto) {
    ModernTextField(
        pet.name ?: "",
        {},
        "Hayvan Adı",
        readOnly = true
    ); Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ModernTextField(
            pet.breed ?: "-",
            {},
            "Cins",
            readOnly = true,
            modifier = Modifier.weight(1f)
        ); ModernTextField(
        pet.age?.toString() ?: "-",
        {},
        "Yaş",
        readOnly = true,
        modifier = Modifier.weight(1f)
    )
    }; Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ModernTextField(
            pet.genus ?: "",
            {},
            "Cinsiyet",
            readOnly = true,
            modifier = Modifier.weight(1f)
        ); ModernTextField(
        if (pet.neutered == true) "Evet" else "Hayır",
        {},
        "Kısırlaştırma",
        readOnly = true,
        modifier = Modifier.weight(1f)
    )
    }
}

@Composable
fun CaretakerPostForm(animalName: String, onIntent: (AddPostIntent) -> Unit) {
    ModernTextField(animalName, {}, "Hayvan Adı", readOnly = true)
}

@Composable
fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true
) {
    Column(modifier.padding(vertical = 6.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
        ); OutlinedTextField(
        value,
        onValueChange,
        readOnly = readOnly,
        placeholder = {
            Text(
                placeholder,
                color = Color.LightGray,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryColor,
            unfocusedBorderColor = Color(0xFFE0E0E0),
            focusedContainerColor = if (readOnly) Color(0xFFF0F0F0) else Color.White,
            unfocusedContainerColor = if (readOnly) Color(0xFFF0F0F0) else SurfaceColor
        ),
        trailingIcon = trailingIcon,
        singleLine = singleLine
    )
    }
}

@Composable
fun DescriptionInput(
    description: String,
    onIntent: (AddPostIntent) -> Unit,
    onFocusChanged: (Boolean) -> Unit
) {
    TextField(
        value = description,
        onValueChange = { onIntent(AddPostIntent.SetDescription(it)) },
        placeholder = { Text("Hikayeni paylaş...", color = Color.LightGray) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .onFocusChanged { onFocusChanged(it.isFocused) },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary)
    ); HorizontalDivider(color = Color(0xFFEFEFEF), thickness = 1.dp)
}

fun finishAndNavigate(
    globalUiViewModel: com.wexec.sempati.core.common.GlobalUiViewModel,
    navController: NavController
) {
    globalUiViewModel.setProfileLoading(true); globalUiViewModel.setDiscoveryLoading(true); navController.popBackStack()
}

suspend fun getBitmapFromUrl(urlString: String): Bitmap? {
    return withContext(Dispatchers.IO) {
        try {
            val url = URL(urlString); BitmapFactory.decodeStream(url.openStream())
        } catch (e: Exception) {
            e.printStackTrace(); null
        }
    }
}