package com.wexec.sempati.feature.main.addpost

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.feature.main.component.data.Post
import com.wexec.sempati.ui.theme.FormBorderColor
import com.wexec.sempati.ui.theme.FormContainerColor
import com.wexec.sempati.ui.theme.InputBackgroundColor
import com.wexec.sempati.ui.theme.PrimaryColor
import com.wexec.sempati.ui.theme.SurfaceColor
import com.wexec.sempati.ui.theme.TextPrimary
import com.wexec.sempati.ui.theme.TextSecondary
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@Composable
fun AddPostScreen(
    navController: NavController,
    viewModel: AddPostViewModel = hiltViewModel()
) {
    val state by viewModel.uiDataState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val onIntent: (AddPostIntent) -> Unit = remember { viewModel::onIntent }
    val context = LocalContext.current


    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState,
        onSuccess = {},
        onError = {}
    )

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.all { it }
        onIntent(AddPostIntent.SetMediaPermission(granted))

        if (!granted) {
            Toast.makeText(
                context,
                "Galeri erişimi için izin gerekli",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.any { it.value }

        onIntent(AddPostIntent.SetLocationPermission(granted))

//        if (!granted) {
//            Toast.makeText(context, "Konum izni verilmedi", Toast.LENGTH_SHORT).show()
//            return@rememberLauncherForActivityResult
//        }

        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(context)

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
            Toast.makeText(context, "Konum izni gerekli", Toast.LENGTH_SHORT).show()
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



    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        AddPostTopBar(
            navController = navController,
            canShare = state.selectedMediaUris.isNotEmpty() && state.description.isNotEmpty(),
            onShare = { onIntent(AddPostIntent.CreatePost) }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
        ) {
            item {
                MediaPreviewArea(
                    selectedMediaUris = state.selectedMediaUris,
                    state = state,
                    onIntent = onIntent,
                    requestMediaPermission = {
                        mediaPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.READ_MEDIA_IMAGES,
                            )
                        )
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

            // Açıklama
            item {
                Text(
                    "Açıklama",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                DescriptionInput(state.description, onIntent)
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
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun MediaPreviewArea(
    selectedMediaUris: List<Uri>,
    state: AddPostDataState,
    onIntent: (AddPostIntent) -> Unit,
    requestMediaPermission: () -> Unit
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEach { uri ->
            val bytes = context.contentResolver.openInputStream(uri)!!.readBytes()
            val body = bytes.toRequestBody("image/*".toMediaType())
            val part = MultipartBody.Part.createFormData(
                "images",
                "img_${System.currentTimeMillis()}.jpg",
                body
            )
            onIntent(AddPostIntent.AddMedia(uri, part))
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Medya",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(110.dp)
        ) {
            // Ekle Butonu
            item {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp))
                        .clickable {
                            if (state.isMediaPermissionGranted) {
                                launcher.launch("image/*")
                            } else {
                                requestMediaPermission()
                            }
                        },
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

            // Seçilen Medyalar
            items(selectedMediaUris) { uri ->
                Box(
                    modifier = Modifier
                        .width(110.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiAnimalSelectionSection(
    pets: List<PetDto>,
    selectedAnimals: List<PetDto>,
    onToggleAnimal: (PetDto) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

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
            // Etiketle Butonu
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

            // Seçilen Hayvanlar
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
        // Başlık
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
    ModernTextField(
        value = animalName,
        onValueChange = {},
        label = "Hayvan Adı",
        readOnly = true
    )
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
    ModernTextField(
        value = animalName,
        onValueChange = {},
        label = "Hayvan Adı",
        readOnly = true
    )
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