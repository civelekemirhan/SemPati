package com.wexec.sempati.feature.main.petstory

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap // MimeType için
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wexec.sempati.R
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common_ui.VideoPlayer // SENIN CORE MODULUNDEKİ PLAYER
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PetStoryScreen(
    petId: Int,
    onCloseClick: () -> Unit,
    viewModel: PetStoryViewModel = hiltViewModel()
) {
    // ... (Bu kısımlar aynı kalıyor)
    val state by viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val globalUiViewModel = LocalGlobalUiViewModel.current

    var showEditSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(petId) {
        viewModel.onIntent(PetStoryIntent.LoadPetStories(petId))
    }

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState,
        onSuccess = { success ->
            val successState = success as UiState.Success<*>
            if (successState.message == "Dostun başarıyla silindi") {
                Toast.makeText(context, successState.message, Toast.LENGTH_SHORT).show()
                globalUiViewModel.setProfileLoading(true)
                globalUiViewModel.setAddPostLoading(true)
                onCloseClick()
            }
            if (successState.message == "Bilgiler güncellendi") {
                Toast.makeText(context, successState.message, Toast.LENGTH_SHORT).show()
                showEditSheet = false
                globalUiViewModel.setProfileLoading(true)
                globalUiViewModel.setAddPostLoading(true)
            }
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            Toast.makeText(context, errorState.message.toString(), Toast.LENGTH_LONG).show()
        }
    )

    if (showEditSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            EditPetContent(
                currentName = state.petName,
                currentAge = state.petAge,
                currentGenus = state.petGenus,
                currentBreed = state.petBreed,
                currentIsNeutered = state.isNeutered,
                currentProfileUrl = state.profileImageUrl,
                onSave = { name, age, genus, breed, isNeutered, imagePart ->
                    viewModel.onIntent(
                        PetStoryIntent.SubmitUpdate(
                            name = name,
                            age = age,
                            genus = genus,
                            breed = breed,
                            isNeutered = isNeutered,
                            image = imagePart
                        )
                    )
                }
            )
        }
    }

    StoryContent(
        state = state,
        onCloseClick = onCloseClick,
        onDeleteClick = { viewModel.onIntent(PetStoryIntent.DeletePet(petId)) },
        onUpdateClick = { showEditSheet = true }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StoryContent(
    state: PetStoryDataState,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onUpdateClick: () -> Unit
) {
    val totalPageCount = state.imageUrls.size + 1
    val pagerState = rememberPagerState(pageCount = { totalPageCount })

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)) {

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page == 0) {
                // Info Card
                PetInfoCardPage(
                    state = state,
                    isOwner = state.isOwner,
                    onDeleteClick = onDeleteClick,
                    onUpdateClick = onUpdateClick
                )
            } else {
                // Story Item (Resim veya Video)
                val mediaUrl = state.imageUrls.getOrNull(page - 1) ?: ""

                // --- VİDEO KONTROLÜ ---
                // Sadece o anki sayfa ise oynat (shouldPlay = true)
                val isCurrentPage = pagerState.currentPage == page

                StoryMediaItem(
                    mediaUrl = mediaUrl,
                    shouldPlay = isCurrentPage
                )
            }
        }

        // --- Progress & Top Bar ---
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(top = 8.dp, start = 12.dp, end = 12.dp, bottom = 24.dp)
        ) {
            StoryProgressIndicator(
                totalCount = totalPageCount,
                currentIndex = pagerState.currentPage
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.petName.ifEmpty { "İsimsiz" },
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(onClick = onCloseClick) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Kapat",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

// --- YENİ STORY MEDIA ITEM (RESİM + VİDEO DESTEKLİ) ---
@Composable
fun StoryMediaItem(
    mediaUrl: String,
    shouldPlay: Boolean
) {
    val isVideo = mediaUrl.lowercase().endsWith(".mp4") ||
            mediaUrl.lowercase().endsWith(".mov") ||
            mediaUrl.lowercase().contains("video")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Loading her zaman altta dursun
        CircularProgressIndicator(color = Color.White.copy(alpha = 0.5f))

        if (isVideo) {
            // Video Player
            VideoPlayer(
                uri = Uri.parse(mediaUrl),
                shouldPlay = shouldPlay, // Sadece ekrandaysa oynat
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Resim
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(mediaUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit // Story'de Fit daha mantıklı, kesilmesin
            )
        }
    }
}

// ... (PetInfoCardPage ve InfoBadge aynı kalıyor) ...
@Composable
fun PetInfoCardPage(
    state: PetStoryDataState,
    isOwner: Boolean,
    onDeleteClick: () -> Unit,
    onUpdateClick: () -> Unit
) {
    // ... (Eski kodun aynısı - Değişiklik yok)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101010)),
        contentAlignment = Alignment.Center
    ) {
        if (!state.profileImageUrl.isNullOrEmpty()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(state.profileImageUrl)
                    .crossfade(true).build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(60.dp)
                    .alpha(0.5f),
                contentScale = ContentScale.Crop
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(state.profileImageUrl ?: R.drawable.anonim)
                        .crossfade(true).build(),
                    contentDescription = "Pet Profile",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color(0xFF00B894), CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = state.petName.ifEmpty { "İsimsiz" },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D3436)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    InfoBadge(icon = Icons.Default.Pets, label = state.petGenus.ifEmpty { "?" })
                    InfoBadge(icon = Icons.Default.Cake, label = "${state.petAge} Yaş")
                    InfoBadge(
                        icon = Icons.Default.HealthAndSafety,
                        label = if (state.isNeutered) "Kısır" else "Değil"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (state.petBreed.isNotEmpty()) {
                    Text(
                        text = "Irk: ${state.petBreed}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (isOwner) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onUpdateClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, Color(0xFF00B894)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(
                                    0xFF00B894
                                )
                            )
                        ) {
                            Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Düzenle", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onDeleteClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF964880))
                        ) {
                            Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sil", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text(
                        text = "Bu sevimli dostun hikayelerini keşfet!",
                        textAlign = TextAlign.Center,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun InfoBadge(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFFF1F2F6)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFF00B894),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray
        )
    }
}

// ... (EditPetContent aynı kalıyor) ...
@Composable
fun EditPetContent(
    currentName: String,
    currentAge: String,
    currentGenus: String,
    currentBreed: String,
    currentIsNeutered: Boolean,
    currentProfileUrl: String?,
    onSave: (String, String, String, String, Boolean, MultipartBody.Part?) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var age by remember { mutableStateOf(currentAge) }
    var breed by remember { mutableStateOf(currentBreed) }
    var selectedGenus by remember { mutableStateOf(currentGenus) }
    var isNeutered by remember { mutableStateOf(currentIsNeutered) }

    // Resim Seçimi
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var multipartImage by remember { mutableStateOf<MultipartBody.Part?>(null) }
    val context = LocalContext.current
    val pickMedia =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                val file =
                    createMultipartFromUri(context, uri) // Güncellenmiş fonksiyonu kullanacak
                if (file != null) {
                    // Burada mimeType tespiti önemli (GÜNCELLENDİ)
                    val type = context.contentResolver.getType(uri) ?: "image/jpeg"
                    val requestFile = file.asRequestBody(type.toMediaTypeOrNull())
                    multipartImage =
                        MultipartBody.Part.createFormData("image", file.name, requestFile)
                }
            }
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Dostunu Güncelle",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFFDFE6E9))
                .clickable {
                    // Hem resim hem video seçebilsin mi? Profil fotoğrafı genelde resimdir.
                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                AsyncImage(
                    model = currentProfileUrl ?: R.drawable.anonim,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AddAPhoto, null, tint = Color.White)
                }
            }
        }
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("İsim") }, modifier = Modifier.weight(1.5f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00B894))
            )
            OutlinedTextField(
                value = age, onValueChange = { age = it },
                label = { Text("Yaş") }, modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00B894))
            )
        }
        Spacer(Modifier.height(16.dp))

        Text(
            "Türü",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start),
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val options = listOf("Kedi", "Köpek")
            options.forEach { option ->
                val selected = selectedGenus.equals(option, ignoreCase = true)
                val bgColor = if (selected) Color(0xFF00B894) else Color(0xFFF1F2F6)
                val textColor = if (selected) Color.White else Color.Gray
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .clickable { selectedGenus = option },
                    contentAlignment = Alignment.Center
                ) {
                    Text(option, color = textColor, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = breed, onValueChange = { breed = it },
            label = { Text("Cinsi (Irk)") }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00B894))
        )
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF1F2F6))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Kısırlaştırılmış mı?", fontWeight = FontWeight.Medium, color = Color.Gray)
            Switch(
                checked = isNeutered,
                onCheckedChange = { isNeutered = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF00B894)
                )
            )
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { onSave(name, age, selectedGenus, breed, isNeutered, multipartImage) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B894))
        ) {
            Text("Kaydet", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun StoryProgressIndicator(totalCount: Int, currentIndex: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(totalCount) { index ->
            val color = if (index <= currentIndex) Color.White else Color.White.copy(alpha = 0.3f)
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clip(CircleShape)
                .background(color))
        }
    }
}

// --- DOSYA OLUŞTURMA (Video Destekli & Düzeltilmiş) ---
fun createMultipartFromUri(context: Context, uri: Uri): File? {
    return try {
        val contentResolver = context.contentResolver
        val inputStream = contentResolver.openInputStream(uri) ?: return null

        // MimeType ve Uzantı tespiti
        val type = contentResolver.getType(uri) ?: "application/octet-stream"
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(type) ?: "jpg"

        val file = File(context.cacheDir, "temp_file_${System.currentTimeMillis()}.$extension")
        val outputStream = FileOutputStream(file)
        inputStream.copyTo(outputStream)

        inputStream.close()
        outputStream.close()
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}