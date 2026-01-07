package com.wexec.sempati.feature.main.addpost

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.wexec.sempati.feature.main.discovery.component.data.Post
import com.wexec.sempati.ui.theme.*

@Composable
fun AddPostScreen(
    navController: NavController,
    viewModel: AddPostViewModel = hiltViewModel()
) {
    val state by viewModel.uiDataState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val onIntent: (AddPostIntent) -> Unit = remember { viewModel::onIntent }
    val context = LocalContext.current
    val globalUiViewModel = LocalGlobalUiViewModel.current
    val isAddPostScreenRefreshByGlobal =
        globalUiViewModel.isAddPostLoading.collectAsStateWithLifecycle()

    // Video oynatma state'i ve Dialog kaldırıldı

    val listState = rememberLazyListState()
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState,
        onSuccess = { success ->
            success as UiState.Success<*>
            if (!success.message.isNullOrEmpty()) {
                Toast.makeText(context, success.message, Toast.LENGTH_SHORT).show()
                globalUiViewModel.setProfileLoading(true)
                globalUiViewModel.setDiscoveryLoading(true)
                navController.popBackStack()
            }
        },
        onError = { error ->
            error as UiState.Error<*>
            Toast.makeText(context, error.message.toString(), Toast.LENGTH_SHORT).show()
        }
    )

    LaunchedEffect(isImeVisible) {
        if (isImeVisible) {
            val lastIndex = listState.layoutInfo.totalItemsCount - 1
            if (lastIndex >= 0) {
                listState.animateScrollToItem(lastIndex)
            }
        }
    }

    LaunchedEffect(isAddPostScreenRefreshByGlobal.value) {
        if (isAddPostScreenRefreshByGlobal.value) {
            viewModel.onIntent(AddPostIntent.Refresh)
            globalUiViewModel.setProfileLoading(false)
        }
    }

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
            val validMediaUris = mutableListOf<Uri>()
            var hasLongVideo = false
            var hasLargeVideo = false

            val maxSizeBytes = (6.5 * 1024 * 1024).toLong()

            uris.forEach { uri ->
                val type = context.contentResolver.getType(uri)

                if (type?.startsWith("video/") == true) {
                    var fileSize: Long = 0
                    val cursor = context.contentResolver.query(uri, null, null, null, null)
                    cursor?.use {
                        val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                        if (it.moveToFirst()) {
                            fileSize = it.getLong(sizeIndex)
                        }
                    }

                    if (fileSize > maxSizeBytes) {
                        hasLargeVideo = true // Dosya çok büyük
                    } else {
                        val retriever = MediaMetadataRetriever()
                        try {
                            retriever.setDataSource(context, uri)
                            val time =
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                            val timeInMillis = time?.toLongOrNull() ?: 0L

                            if (timeInMillis > 30000) { // 30 Saniye
                                hasLongVideo = true
                            } else {
                                validMediaUris.add(uri)
                            }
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

            if (hasLargeVideo) {
                Toast.makeText(
                    context,
                    "Maksimum 6 MB boyutunda video yükleyebilirsiniz.",
                    Toast.LENGTH_LONG
                ).show()
            }

            if (hasLongVideo) {
                Toast.makeText(context, "30 saniyeden uzun videolar eklenemez.", Toast.LENGTH_LONG)
                    .show()
            }

            if (validMediaUris.isNotEmpty()) {
                onIntent(AddPostIntent.ProcessMedia(context, validMediaUris))
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.any { it.value }
        onIntent(AddPostIntent.SetLocationPermission(granted))

        if (granted) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    location?.let {
                        onIntent(
                            AddPostIntent.SetLocation(
                                it.latitude.toString(),
                                it.longitude.toString()
                            )
                        )
                    }
                }
            } catch (e: SecurityException) {
                Toast.makeText(context, "Konum alınamadı", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            AddPostTopBar(
                navController = navController,
                canShare = state.selectedMediaUris.isNotEmpty() && state.description.isNotEmpty(),
                onShare = { onIntent(AddPostIntent.CreatePost) }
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
                        mediaPickerLauncher.launch("*/*")
                    }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }

            item {
                PostTypeSelectionSection(state.selectedPostType, onIntent)
            }

            item { Spacer(Modifier.height(20.dp)) }

            item {
                MultiAnimalSelectionSection(
                    pets = state.pets,
                    selectedAnimals = state.selectedAnimals,
                    onToggleAnimal = { onIntent(AddPostIntent.ToggleAnimal(it)) }
                )
            }

            if (state.selectedPostType != Post.PostType.STANDART_POST &&
                state.selectedAnimals.isNotEmpty()
            ) {
                item { Spacer(Modifier.height(16.dp)) }

                items(state.selectedAnimals) { pet ->
                    AnimalFormCard(
                        pet = pet,
                        postType = state.selectedPostType,
                        state = state,
                        onIntent = onIntent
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
                DescriptionInput(state.description, onIntent)
            }

            item {
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPostTopBar(
    navController: NavController,
    canShare: Boolean,
    onShare: () -> Unit
) {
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
                    contentDescription = "Kapat",
                    tint = TextPrimary
                )
            }
        },
        actions = {
            TextButton(
                onClick = onShare,
                enabled = canShare
            ) {
                Text(
                    text = "Paylaş",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (canShare) PrimaryColor else Color.LightGray
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        )
    )
}

@Composable
fun MediaPreviewArea(
    selectedMediaUris: List<Uri>,
    onIntent: (AddPostIntent) -> Unit,
    onAddClick: () -> Unit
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
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Ekle",
                            tint = PrimaryColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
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
                ) {
                    // 🔥 VIDEO FRAME DECODER İLE THUMBNAIL GÖSTERİMİ 🔥
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(uri)
                            .decoderFactory(VideoFrameDecoder.Factory()) // Videodan resim üretir
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (isVideo) {
                        // Video olduğunu belli etmek için ikon (Tıklanabilir değil, sadece gösterge)
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PlayCircle,
                                contentDescription = "Video",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .clickable { onIntent(AddPostIntent.RemoveMedia(uri)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Sil",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

// ... Diğer bileşenler (MultiAnimalSelectionSection, PostTypeSelectionSection vb.) aynı kalıyor ...
// Kod tekrarı olmaması için buraya eklemiyorum, üstteki kodda değişiklik yok.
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
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = false,
                    onClick = { showDialog = true },
                    label = { Text("Etiketle", fontWeight = FontWeight.Bold) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Add,
                            null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = PrimaryColor.copy(alpha = 0.1f),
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
                    trailingIcon = {
                        Icon(
                            Icons.Default.Close,
                            null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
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
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(pets) { pet ->
                            val isSelected = selectedAnimals.any { it.id == pet.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleAnimal(pet) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { onToggleAnimal(pet) },
                                    colors = CheckboxDefaults.colors(checkedColor = PrimaryColor)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(pet.name ?: "", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Tamam", color = PrimaryColor, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color.White
            )
        } else {
            Toast.makeText(context, "Hiç dost eklememişsin", Toast.LENGTH_SHORT)
        }
    }
}

@Composable
fun PostTypeSelectionSection(
    selectedPostType: Post.PostType,
    onIntent: (AddPostIntent) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Gönderi Türü",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        var expanded by remember { mutableStateOf(false) }
        val currentTypeName = selectedPostType.type

        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(InputBackgroundColor)
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = currentTypeName,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondary)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                Post.PostType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = type.type,
                                color = if (type == selectedPostType) PrimaryColor else TextPrimary,
                                fontWeight = if (type == selectedPostType) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onIntent(AddPostIntent.SetPostType(type))
                            expanded = false
                        }
                    )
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(FormContainerColor, RoundedCornerShape(12.dp))
            .border(1.dp, FormBorderColor, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Pets,
                contentDescription = null,
                tint = PrimaryColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${pet.name} Detayları",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        when (postType) {
            Post.PostType.LOST_POST -> LostPostForm(pet.name ?: "", state, onIntent)
            Post.PostType.ADOPTION_POST -> AdoptionPostForm(pet)
            Post.PostType.CARETAKER_REQUEST -> CaretakerPostForm(pet.name ?: "", onIntent)
            else -> {}
        }
    }
}

@Composable
fun LostPostForm(animalName: String, state: AddPostDataState, onIntent: (AddPostIntent) -> Unit) {
    ModernTextField(value = animalName, onValueChange = {}, label = "Hayvan Adı", readOnly = true)
}

@Composable
fun AdoptionPostForm(pet: PetDto) {
    ModernTextField(
        value = pet.name ?: "",
        onValueChange = {},
        label = "Hayvan Adı",
        readOnly = true
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ModernTextField(
            value = pet.breed ?: "-",
            onValueChange = {},
            label = "Cins",
            readOnly = true,
            modifier = Modifier.weight(1f)
        )
        ModernTextField(
            value = pet.age?.toString() ?: "-",
            onValueChange = {},
            label = "Yaş",
            readOnly = true,
            modifier = Modifier.weight(1f)
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ModernTextField(
            value = pet.genus ?: "",
            onValueChange = {},
            label = "Cinsiyet",
            readOnly = true,
            modifier = Modifier.weight(1f)
        )
        ModernTextField(
            value = if (pet.neutered == true) "Evet" else "Hayır",
            onValueChange = {},
            label = "Kısırlaştırma",
            readOnly = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun CaretakerPostForm(animalName: String, onIntent: (AddPostIntent) -> Unit) {
    ModernTextField(value = animalName, onValueChange = {}, label = "Hayvan Adı", readOnly = true)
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
    Column(modifier = modifier.padding(vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            placeholder = {
                Text(
                    text = placeholder,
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
fun DescriptionInput(description: String, onIntent: (AddPostIntent) -> Unit) {
    TextField(
        value = description,
        onValueChange = { onIntent(AddPostIntent.SetDescription(it)) },
        placeholder = { Text("Hikayeni paylaş...", color = Color.LightGray) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary)
    )
    HorizontalDivider(color = Color(0xFFEFEFEF), thickness = 1.dp)
}