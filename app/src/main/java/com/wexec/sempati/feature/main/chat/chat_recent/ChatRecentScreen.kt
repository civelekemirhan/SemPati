package com.wexec.sempati.feature.main.chat.chat_recent

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wexec.sempati.R
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.core.common.model.ChatSummary
import com.wexec.sempati.core.common.model.SummaryUser
import com.wexec.sempati.core.common.model.UserIcon
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale


private val ChatBackground = Color.White
private val TextTitleColor = Color(0xFF111B21)
private val TextSubtitleColor = Color(0xFF667781)
private val AccentColor = Color(0xFF00A884)
private val DividerColor = Color(0xFFF0F2F5)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatRecentScreen(
    onChatClick: (Int, String, String?) -> Unit,
    viewModel: ChatRecentViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dataState by viewModel.uiDataState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onIntent(ChatRecentIntent.Refresh)
    }

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState,
        onSuccess = {},
        onError = { error ->
            val errorState = error as UiState.Error<*>
            Toast.makeText(context, errorState.message.toString(), Toast.LENGTH_SHORT).show()
        }
    )

    if (dataState.isBlockedDialogVisible) {
        BlockedUsersDialog(
            blockedUsers = dataState.blockedUsers,
            onDismiss = { viewModel.onIntent(ChatRecentIntent.HideBlockedUsers) },
            onUnblock = { userId -> viewModel.onIntent(ChatRecentIntent.UnblockUser(userId)) }
        )
    }

    Scaffold(
        topBar = {
            ChatRecentTopBar(
                isSearchActive = dataState.isSearchActive,
                searchQuery = dataState.searchQuery,
                onSearchQueryChange = { viewModel.onIntent(ChatRecentIntent.SearchQueryChanged(it)) },
                onToggleSearch = { viewModel.onIntent(ChatRecentIntent.ToggleSearch(it)) },
                onShowBlockedUsers = { viewModel.onIntent(ChatRecentIntent.ShowBlockedUsers) }
            )
        },
        containerColor = ChatBackground
    ) { paddingValues ->
        ChatRecentListContent(
            modifier = Modifier.padding(paddingValues),
            chatList = dataState.chatRecentList,
            onChatClick = onChatClick,
            onDeleteChat = { chatId -> viewModel.onIntent(ChatRecentIntent.DeleteChat(chatId)) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatRecentTopBar(
    isSearchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onShowBlockedUsers: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            if (isSearchActive) {
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Sohbet ara...", color = Color.Gray) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "Sohbetler",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextTitleColor
                )
            }
        },
        navigationIcon = {
            if (isSearchActive) {
                IconButton(onClick = { onToggleSearch(false) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kapat", tint = TextTitleColor)
                }
            }
        },
        actions = {
            if (!isSearchActive) {
                IconButton(onClick = { onToggleSearch(true) }) {
                    Icon(
                        Icons.Default.Search,
                        "Ara",
                        tint = TextTitleColor,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, "Menü", tint = TextTitleColor)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Engellenenler") },
                            leadingIcon = { Icon(Icons.Default.Block, null, tint = Color.Red) },
                            onClick = {
                                showMenu = false
                                onShowBlockedUsers()
                            }
                        )
                    }
                }
            } else {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, "Temizle", tint = Color.Gray)
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ChatBackground,
            scrolledContainerColor = ChatBackground
        ),
    )
}

@Composable
fun BlockedUsersDialog(
    blockedUsers: List<SummaryUser>,
    onDismiss: () -> Unit,
    onUnblock: (Long) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp, max = 500.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Engellenen Kullanıcılar",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextTitleColor
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (blockedUsers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Engellenen kullanıcı yok.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(blockedUsers) { user ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val iconSelector = UserIcon.entries
                                    .find { it.displayName == user.profileIcon }
                                    ?.iconResId ?: R.drawable.anonim
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(iconSelector)
                                        .crossfade(true).build(),
                                    placeholder = painterResource(R.drawable.anonim),
                                    error = painterResource(R.drawable.anonim),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = user.nickname ?: "",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Button(
                                    onClick = { onUnblock(user.id ?: 0L) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(
                                            0xFFFFEBEE
                                        ), contentColor = Color.Red
                                    ),
                                    contentPadding = PaddingValues(
                                        horizontal = 12.dp,
                                        vertical = 4.dp
                                    ),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Kaldır", fontSize = 12.sp)
                                }
                            }
                            HorizontalDivider(color = DividerColor)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
                ) {
                    Text("Kapat")
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatRecentListContent(
    modifier: Modifier = Modifier,
    chatList: List<ChatSummary>,
    onChatClick: (Int, String, String?) -> Unit,
    onDeleteChat: (String) -> Unit
) {
    if (chatList.isEmpty()) {
        EmptyChatState(modifier)
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize()
        ) {
            items(
                items = chatList,
                key = { it.userId }
            ) { chatSummary ->
                ChatListItem(
                    userIcon = chatSummary.profileIcon ?: "ICON",
                    chat = chatSummary,
                    onClick = {
                        onChatClick(
                            chatSummary.userId,
                            chatSummary.nickname,
                            chatSummary.profileIcon
                        )
                    },
                    onDelete = { onDeleteChat(chatSummary.userId.toString()) }
                )
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = DividerColor,
                    modifier = Modifier.padding(start = 80.dp, end = 16.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyChatState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ChatBubbleOutline,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Henüz mesajın yok",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextSubtitleColor
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatListItem(
    userIcon: String,
    chat: ChatSummary,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showMenu = true }
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(56.dp)
        ) {
            val iconSelector = UserIcon.entries
                .find { it.displayName == userIcon }
                ?.iconResId ?: R.drawable.anonim
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(iconSelector)
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(R.drawable.anonim),
                error = painterResource(R.drawable.anonim),
                contentDescription = "Profil Resmi",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray.copy(alpha = 0.2f)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.nickname,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextTitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = formatTime(chat.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 12.sp,
                    color = TextSubtitleColor,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val messageText = if (chat.type == "IMAGE") "📷 Fotoğraf" else chat.lastMessage

                Text(
                    text = messageText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSubtitleColor,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            modifier = Modifier.background(Color.White)
        ) {
            DropdownMenuItem(
                text = { Text("Sohbeti Sil", color = Color.Red) },
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) },
                onClick = {
                    onDelete()
                    showMenu = false
                }
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatTime(timestamp: String?): String {
    if (timestamp.isNullOrEmpty()) return ""
    return try {
        val serverDateTime = LocalDateTime.parse(timestamp)

        val messageDate = serverDateTime
            .atZone(ZoneId.of("UTC"))
            .withZoneSameInstant(ZoneId.systemDefault())
            .toLocalDateTime()

        val now = LocalDateTime.now()

        when {
            messageDate.toLocalDate() == now.toLocalDate() -> {
                DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()).format(messageDate)
            }

            messageDate.toLocalDate() == now.minusDays(1).toLocalDate() -> {
                "Dün"
            }

            messageDate.toLocalDate().isAfter(now.minusDays(7).toLocalDate()) -> {
                DateTimeFormatter.ofPattern("EEEE", Locale("tr")).format(messageDate)
            }

            else -> {
                DateTimeFormatter.ofPattern("dd.MM.yy").format(messageDate)
            }
        }
    } catch (e: Exception) {
        ""
    }
}