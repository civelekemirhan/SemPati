package com.wexec.sempati.feature.main.chat.chatdetail

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.wexec.sempati.R
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.ChatMessage
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.core.common.model.getHeaderDate
import com.wexec.sempati.core.common.util.AudioRecorder
import com.wexec.sempati.core.common.util.FileUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    recipientId: Int,
    recipientName: String,
    recipientAvatar: String?,
    onBackClick: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // --- 1. Bildirim Engelleme (Aktif Sohbet) ---
    DisposableEffect(recipientId) {
        ChatStateManager.activeRecipientUserId = recipientId
        onDispose { ChatStateManager.activeRecipientUserId = null }
    }

    // --- 2. State Tanımları ---
    var fullScreenImageUrl by remember { mutableStateOf<String?>(null) }
    val audioRecorder = remember { AudioRecorder(context) }
    var isRecording by remember { mutableStateOf(false) }

    // --- 3. İzin ve Galeri Başlatıcıları ---
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) Toast.makeText(
            context,
            "İzin verildi. Kayıt için basılı tutun.",
            Toast.LENGTH_SHORT
        ).show()
        else Toast.makeText(context, "Ses kaydı için izin gerekli.", Toast.LENGTH_SHORT).show()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val file = FileUtil.from(context, it)
            if (file != null) viewModel.onIntent(ChatIntent.SendImage(file))
        }
    }

    LaunchedEffect(recipientId) {
        viewModel.onIntent(ChatIntent.SetRecipient(recipientId))
    }

    val uiState by viewModel.uiState.collectAsState()
    val dataState by viewModel.uiDataState.collectAsState()

    val iconSelector: Int = UserIcon.entries
        .find { it.displayName == recipientAvatar }
        ?.iconResId ?: R.drawable.anonim

    // --- Tam Ekran Resim Dialogu ---
    if (fullScreenImageUrl != null) {
        FullScreenImageDialog(
            imageUrl = fullScreenImageUrl!!,
            onDismiss = { fullScreenImageUrl = null }
        )
    }

    ChatContent(
        recipientName = recipientName,
        recipientAvatar = iconSelector,
        messages = dataState.messages,
        inputText = dataState.messageInput,
        isConnected = dataState.isConnected,
        isRecording = isRecording,
        onBackClick = onBackClick,
        onInputChange = { viewModel.onIntent(ChatIntent.InputChanged(it)) },
        onSendMessage = { viewModel.onIntent(ChatIntent.SendMessage(dataState.messageInput)) },
        onDeleteMessage = { messageId -> viewModel.onIntent(ChatIntent.DeleteMessage(messageId)) },
        onAttachClick = { galleryLauncher.launch("image/*") },
        onImageClick = { url -> fullScreenImageUrl = url },
        // 🔥 Engelleme İşlemi
        onBlockUser = {
            viewModel.onIntent(ChatIntent.BlockUser)
            Toast.makeText(context, "Kullanıcı engellendi", Toast.LENGTH_SHORT).show()
            onBackClick() // Engelledikten sonra çık
        },
        onStartRecording = {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                isRecording = true
                audioRecorder.startRecording()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        onStopRecording = {
            if (isRecording) {
                isRecording = false
                val file = audioRecorder.stopRecording()
                if (file != null && file.exists() && file.length() > 0) {
                    viewModel.onIntent(ChatIntent.SendAudio(file))
                } else {
                    Toast.makeText(context, "Kayıt çok kısa", Toast.LENGTH_SHORT).show()
                }
            }
        }
    )

    UiStateHandler(viewModel = viewModel, uiState = uiState, onSuccess = {}, onError = {})
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatContent(
    recipientName: String,
    recipientAvatar: Int,
    messages: List<ChatMessage>,
    inputText: String,
    isConnected: Boolean,
    isRecording: Boolean,
    onBackClick: () -> Unit,
    onInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onAttachClick: () -> Unit,
    onImageClick: (String) -> Unit,
    onBlockUser: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit
) {
    val listState = rememberLazyListState()
    val groupedMessages = remember(messages) { messages.groupBy { it.getHeaderDate() } }

    // Menü görünürlük durumu
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size + groupedMessages.size + 5)
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(recipientAvatar),
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                recipientName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1
                            )
                            Text(
                                if (isConnected) "Çevrimiçi" else "Bağlanıyor...",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isConnected) Color(0xFF4CAF50) else Color.Gray
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Geri"
                        )
                    }
                },
                actions = {
                    // 🔥 3 Nokta Menüsü (Engelleme)
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, "Seçenekler")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Engelle",
                                        color = Color.Red,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = { Icon(Icons.Default.Block, null, tint = Color.Red) },
                                onClick = {
                                    showMenu = false
                                    onBlockUser()
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            ChatInputBar(
                inputText = inputText,
                onInputChange = onInputChange,
                onSendMessage = onSendMessage,
                onAttachClick = onAttachClick,
                onStartRecording = onStartRecording,
                onStopRecording = onStopRecording,
                isRecording = isRecording,
                isEnabled = isConnected,
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEFE7DE))
                .padding(padding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groupedMessages.forEach { (date, msgs) ->
                    item { DateHeader(date) }
                    items(msgs) { msg ->
                        MessageBubble(
                            message = msg,
                            onDelete = { onDeleteMessage(msg.id ?: 0L) },
                            onImageClick = onImageClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DateHeader(date: String) {
    Box(Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(
            date,
            style = MaterialTheme.typography.labelSmall,
            color = Color.DarkGray,
            modifier = Modifier
                .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ChatInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onAttachClick: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    isRecording: Boolean,
    isEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val showMic = inputText.isBlank()

    Row(
        modifier = modifier
            .background(Color.White)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ataç
        IconButton(onClick = { if (isEnabled) onAttachClick() }) {
            Icon(Icons.Default.AttachFile, contentDescription = "Medya", tint = Color.Gray)
        }

        // Orta Kısım (Kayıt Bilgisi veya TextField)
        if (isRecording) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFFFEBEE)),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "🎤 Kaydediliyor... (Bırak)",
                    color = Color.Red,
                    modifier = Modifier.padding(start = 16.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            TextField(
                value = inputText,
                onValueChange = onInputChange,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp)),
                placeholder = { Text("Mesaj yazın...") },
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFFF0F0F0),
                    unfocusedContainerColor = Color(0xFFF0F0F0)
                ),
                maxLines = 4
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Sağ Buton (Mikrofon veya Gönder)
        if (showMic) {
            // 🔥 Çakışmayı önleyen Surface + pointerInput çözümü
            Surface(
                shape = CircleShape,
                color = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(48.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                if (isEnabled) {
                                    try {
                                        onStartRecording() // Basınca Başla
                                        awaitRelease()     // Bırakmayı bekle
                                    } finally {
                                        onStopRecording()  // Bırakınca Durdur
                                    }
                                }
                            }
                        )
                    },
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Kaydet",
                        tint = Color.White
                    )
                }
            }
        } else {
            // Standart Gönder Butonu
            FloatingActionButton(
                onClick = { if (isEnabled) onSendMessage() },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                if (isEnabled) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Gönder", tint = Color.White)
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: ChatMessage,
    onDelete: () -> Unit,
    onImageClick: (String) -> Unit
) {
    val isFromMe = message.isFromMe
    val clipboardManager = LocalClipboardManager.current
    var showMenu by remember { mutableStateOf(false) }

    val alignment = if (isFromMe) Alignment.CenterEnd else Alignment.CenterStart
    val backgroundColor = if (isFromMe) Color(0xFFDCF8C6) else Color.White

    val shape = if (isFromMe) {
        RoundedCornerShape(12.dp, 0.dp, 12.dp, 12.dp)
    } else {
        RoundedCornerShape(0.dp, 12.dp, 12.dp, 12.dp)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 120.dp, max = 320.dp)
                .clip(shape)
                .background(backgroundColor)
                .combinedClickable(
                    onClick = { },
                    onLongClick = { showMenu = true }
                )
                .padding(4.dp)
        ) {
            when (message.type) {
                "IMAGE" -> {
                    AsyncImage(
                        model = message.content,
                        contentDescription = "Gönderilen Resim",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onImageClick(message.content) }, // Tıklayınca büyüt
                        contentScale = ContentScale.Crop
                    )
                }

                "AUDIO" -> {
                    // 🔥 WhatsApp Tarzı Oynatıcı
                    AudioMessagePlayer(
                        audioUrl = message.content,
                        isFromMe = isFromMe
                    )
                }

                else -> {
                    Text(
                        text = message.content,
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = message.timeFormatted,
                color = if (isFromMe) Color(0xFF536D56) else Color.Gray,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 6.dp, bottom = 2.dp)
            )

            // Mesaj Menüsü
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier.background(Color.White)
            ) {
                DropdownMenuItem(
                    text = { Text("Kopyala") },
                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                    onClick = {
                        clipboardManager.setText(AnnotatedString(message.content))
                        showMenu = false
                    }
                )
                if (isFromMe) {
                    DropdownMenuItem(
                        text = { Text("Sil", color = Color.Red) },
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) },
                        onClick = {
                            onDelete()
                            showMenu = false
                        }
                    )
                }
            }
        }
    }
}

// 🔥 Özelleştirilmiş Ses Oynatıcı
@Composable
fun AudioMessagePlayer(
    audioUrl: String,
    isFromMe: Boolean,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(0) }
    var isBuffering by remember { mutableStateOf(false) }

    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val mediaPlayer = remember {
        MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isActive && isPlaying) {
                try {
                    if (mediaPlayer.isPlaying) {
                        currentPosition = mediaPlayer.currentPosition
                        if (!isDragging && duration > 0) {
                            sliderPosition = currentPosition.toFloat() / duration.toFloat()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(100)
            }
        }
    }

    val iconColor = if (isFromMe) Color(0xFF536D56) else Color(0xFF6E7377)
    val trackColor = if (isFromMe) Color(0xFF96C299) else Color(0xFFD3D3D3)
    val progressColor = if (isFromMe) Color(0xFF536D56) else Color(0xFF6E7377)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        // Play/Pause Butonu
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.05f))
                .clickable {
                    try {
                        if (isPlaying) {
                            mediaPlayer.pause()
                            isPlaying = false
                        } else {
                            if (duration == 0) {
                                isBuffering = true
                                mediaPlayer.setDataSource(audioUrl)
                                mediaPlayer.prepareAsync()
                                mediaPlayer.setOnPreparedListener { mp ->
                                    isBuffering = false
                                    duration = mp.duration
                                    mp.start()
                                    isPlaying = true
                                }
                                mediaPlayer.setOnCompletionListener {
                                    isPlaying = false
                                    sliderPosition = 0f
                                    currentPosition = 0
                                }
                            } else {
                                mediaPlayer.start()
                                isPlaying = true
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        isBuffering = false
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = iconColor
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Slider ve Süre
        Column(modifier = Modifier.weight(1f)) {
            Slider(
                value = sliderPosition,
                onValueChange = {
                    isDragging = true
                    sliderPosition = it
                },
                onValueChangeFinished = {
                    if (duration > 0) {
                        val newPosition = (sliderPosition * duration).toInt()
                        mediaPlayer.seekTo(newPosition)
                        currentPosition = newPosition
                    }
                    isDragging = false
                },
                colors = SliderDefaults.colors(
                    thumbColor = progressColor,
                    activeTrackColor = progressColor,
                    inactiveTrackColor = trackColor
                ),
                modifier = Modifier.height(20.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    formatDuration(currentPosition),
                    style = MaterialTheme.typography.labelSmall,
                    color = iconColor,
                    fontSize = 11.sp
                )
                Text(
                    if (duration > 0) formatDuration(duration) else "--:--",
                    style = MaterialTheme.typography.labelSmall,
                    color = iconColor,
                    fontSize = 11.sp
                )
            }
        }

        Icon(
            Icons.Default.Mic,
            null,
            tint = trackColor,
            modifier = Modifier
                .size(20.dp)
                .padding(start = 4.dp)
        )
    }
}

fun formatDuration(millis: Int): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

// 🔥 Tam Ekran Resim Görüntüleyici
@Composable
fun FullScreenImageDialog(imageUrl: String, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)) {
            var scale by remember { mutableFloatStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }

            AsyncImage(
                model = imageUrl,
                contentDescription = "Full Screen",
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 4f)
                            if (scale > 1f) offset += pan else offset = Offset.Zero
                        }
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    ),
                contentScale = ContentScale.Fit
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(Icons.Default.Close, "Kapat", tint = Color.White)
            }
        }
    }
}