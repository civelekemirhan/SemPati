package com.wexec.sempati.feature.main.addpost

import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.wexec.sempati.feature.main.component.data.Post


data class AnimalExtraDetail(
    val breed: String,
    val age: String,
    val vaccine: String = "Tam",
    val spayed: String = "Evet"
)

val animalDetailsMap = mapOf(
    1 to AnimalExtraDetail("Tekir", "2 Yaş"),
    2 to AnimalExtraDetail("British", "1 Yaş"),
    3 to AnimalExtraDetail("Golden", "3 Yaş"),
    4 to AnimalExtraDetail("Husky", "4 Yaş"),
    5 to AnimalExtraDetail("Bombay", "6 Aylık")
)


val PrimaryColor = Color(0xFF6C5CE7)
val SurfaceColor = Color(0xFFFAFAFA)
val InputBackgroundColor = Color(0xFFF1F1F1)
val TextPrimary = Color(0xFF111827)
val TextSecondary = Color(0xFF6B7280)
val FormContainerColor = Color(0xFFF8F9FA)
val FormBorderColor = Color(0xFFE5E7EB)

val CardCornerRadius = 12.dp

val postTypeUINames = mapOf(
    Post.PostType.STANDART_POST to "Normal",
    Post.PostType.LOST_POST to "Kayıp İlanı",
    Post.PostType.ADOPTION_POST to "Sahiplendirme",
    Post.PostType.CARETAKER_REQUEST to "Bakıcı",
)


@Composable
fun AddPostScreen(
    viewModel: AddPostViewModel = hiltViewModel(),
    navController: NavController
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = viewModel.uiDataState.collectAsState().value

    var multiSelectedAnimals by remember { mutableStateOf(setOf<Int>()) }

    val onIntent: (AddPostIntent) -> Unit = remember { viewModel::onIntent }

    LaunchedEffect(lifecycleOwner) {
        viewModel.events.collect { event ->
            when (event) {
                AddPostEvent.PostCreatedSuccessfully -> {
                    Toast.makeText(context, "🎉 Paylaşım başarıyla oluşturuldu!", Toast.LENGTH_LONG)
                        .show()
                    navController.popBackStack()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AddPostTopBar(
                navController = navController,

                canShare = state.selectedMediaUrls.isNotEmpty() && state.description.isNotEmpty(),
                onShare = { onIntent(AddPostIntent.CreatePost) }
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
        ) {

            item { MediaPreviewArea(state.selectedMediaUrls, onIntent) }

            item { Spacer(modifier = Modifier.height(24.dp)) }


            item { PostTypeSelectionSection(state.selectedPostType, onIntent) }

            item { Spacer(modifier = Modifier.height(20.dp)) }


            item {
                MultiAnimalSelectionSection(
                    selectedIds = multiSelectedAnimals,
                    onToggleAnimal = { id ->
                        multiSelectedAnimals = if (multiSelectedAnimals.contains(id)) {
                            multiSelectedAnimals - id
                        } else {
                            multiSelectedAnimals + id
                        }


                        if (multiSelectedAnimals.isNotEmpty()) {
                            onIntent(AddPostIntent.SetAnimal(multiSelectedAnimals.first()))
                        } else {
                            onIntent(AddPostIntent.UnselectAnimal)
                        }
                    }
                )
            }


            if (state.selectedPostType != Post.PostType.STANDART_POST && multiSelectedAnimals.isNotEmpty()) {
                item { Spacer(modifier = Modifier.height(16.dp)) }

                items(multiSelectedAnimals.toList()) { animalId ->
                    val animalName = mockAnimals.find { it.id == animalId }?.name ?: "Bilinmeyen"
                    val animalDetails = animalDetailsMap[animalId] ?: AnimalExtraDetail("", "")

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
                                text = "$animalName Detayları", // Örn: Pamuk Detayları
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))


                        when (state.selectedPostType) {
                            Post.PostType.LOST_POST -> LostPostForm(animalName, state, onIntent)
                            Post.PostType.ADOPTION_POST -> AdoptionPostForm(
                                animalName,
                                animalDetails
                            )

                            Post.PostType.CARETAKER_REQUEST -> CaretakerPostForm(
                                animalName,
                                onIntent
                            )

                            else -> {}
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }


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
    selectedMediaUrls: List<String>,
    onIntent: (AddPostIntent) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val paths = uris.map { it.toString() }
        onIntent(AddPostIntent.SetMedia(paths))
    }

    val cleanList = remember(selectedMediaUrls) { selectedMediaUrls.filter { it.isNotBlank() } }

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

            item {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(CardCornerRadius))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(CardCornerRadius))
                        .clickable { launcher.launch("image/*") },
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

            items(cleanList) { url ->
                Box(
                    modifier = Modifier
                        .width(110.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(CardCornerRadius))
                        .background(Color.LightGray)
                ) {
                    AsyncImage(
                        model = Uri.parse(url),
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
                            .clickable { onIntent(AddPostIntent.RemoveMedia(url)) },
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
    selectedIds: Set<Int>,
    onToggleAnimal: (Int) -> Unit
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


            items(mockAnimals.filter { selectedIds.contains(it.id) }) { animal ->
                FilterChip(
                    selected = true,
                    onClick = { onToggleAnimal(animal.id) },
                    label = { Text(animal.name) },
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
                    items(mockAnimals) { animal ->
                        val isSelected = selectedIds.contains(animal.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleAnimal(animal.id) }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleAnimal(animal.id) },
                                colors = CheckboxDefaults.colors(checkedColor = PrimaryColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(animal.name, style = MaterialTheme.typography.bodyLarge)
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
fun PostTypeSelectionSection(selectedPostType: Post.PostType, onIntent: (AddPostIntent) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Gönderi Türü", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Spacer(modifier = Modifier.height(8.dp))

        var expanded by remember { mutableStateOf(false) }
        val currentTypeName = postTypeUINames[selectedPostType] ?: selectedPostType.name

        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(CardCornerRadius))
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
                                text = postTypeUINames[type] ?: type.name,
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
fun LostPostForm(animalName: String, state: AddPostDataState, onIntent: (AddPostIntent) -> Unit) {
    ModernTextField(value = animalName, onValueChange = {}, label = "Hayvan Adı", readOnly = true)
    ModernTextField(
        value = state.locationString ?: "",
        onValueChange = {},
        label = "Son Görülen Konum",
        readOnly = true,
        placeholder = "Konum ekle...",
        trailingIcon = {
            IconButton(onClick = {
                if (state.isLocationPermissionGranted) {
                    onIntent(AddPostIntent.SetLocation("İstanbul/Kadıköy"))
                } else {
                    onIntent(AddPostIntent.SetLocationPermission(true))
                }
            }) {
                Icon(Icons.Default.LocationOn, null, tint = PrimaryColor)
            }
        }
    )
}

@Composable
fun AdoptionPostForm(animalName: String, details: AnimalExtraDetail) {
    ModernTextField(value = animalName, onValueChange = {}, label = "Hayvan Adı", readOnly = true)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ModernTextField(
            value = details.breed,
            onValueChange = {},
            label = "Cins",
            readOnly = true,
            modifier = Modifier.weight(1f)
        )
        ModernTextField(
            value = details.age,
            onValueChange = {},
            label = "Yaş",
            readOnly = true,
            modifier = Modifier.weight(1f)
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ModernTextField(
            value = details.vaccine,
            onValueChange = {},
            label = "Aşı",
            readOnly = true,
            modifier = Modifier.weight(1f)
        )
        ModernTextField(
            value = details.spayed,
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
    ModernTextField(
        value = "",
        onValueChange = { onIntent(AddPostIntent.SetAnimalNotes(it)) },
        label = "Özel Notlar",
        placeholder = "Not ekle...",
        readOnly = false,
        singleLine = false,
        modifier = Modifier.height(100.dp)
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
            value = value, onValueChange = onValueChange, readOnly = readOnly,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryColor, unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = if (readOnly) Color(0xFFF0F0F0) else Color.White,
                unfocusedContainerColor = if (readOnly) Color(0xFFF0F0F0) else SurfaceColor
            ),
            trailingIcon = trailingIcon, singleLine = singleLine
        )
    }
}

@Composable
fun DescriptionInput(description: String, onIntent: (AddPostIntent) -> Unit) {
    TextField(
        value = description, onValueChange = { onIntent(AddPostIntent.SetDescription(it)) },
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
    Divider(color = Color(0xFFEFEFEF), thickness = 1.dp)
}

fun getFormTitle(type: Post.PostType): String {
    return when (type) {
        Post.PostType.LOST_POST -> "Kayıp Bilgileri"
        Post.PostType.ADOPTION_POST -> "Sahiplendirme Detayları"
        Post.PostType.CARETAKER_REQUEST -> "İhtiyaç Detayları"
        else -> "Detaylar"
    }
}