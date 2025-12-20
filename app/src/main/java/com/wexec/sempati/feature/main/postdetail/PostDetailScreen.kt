package com.wexec.sempati.feature.main.postdetail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.wexec.sempati.core.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: Int?,
    onBackClick: () -> Unit,
    viewModel: PostDetailViewModel = hiltViewModel()
) {
    val uiDataState by viewModel.uiDataState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current


    var showSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(postId) {
        postId?.let { viewModel.onIntent(PostDetailIntent.LoadPostDetail(it)) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("GÖNDERİ", fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = { showSheet = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Seçenekler")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues).background(Color.White)) {
            if (uiState is UiState.Loading && uiDataState.postItem == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), strokeWidth = 2.dp, color = Color.Black)
            } else {
                PullToRefreshBox(
                    isRefreshing = uiState is UiState.Loading,
                    onRefresh = { postId?.let { viewModel.onIntent(PostDetailIntent.LoadPostDetail(it)) } },
                    modifier = Modifier.fillMaxSize()
                ) {
                    uiDataState.postItem?.let { post ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF2F2F2))
                                        .border(0.5.dp, Color.LightGray.copy(alpha = 0.4f), CircleShape)
                                ) {
                                    AsyncImage(
                                        model = post.user?.profileIcon,
                                        contentDescription = null,
                                        placeholder = rememberVectorPainter(Icons.Default.Person),
                                        error = rememberVectorPainter(Icons.Default.Person),
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = post.user?.nickname ?: "kullanici",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    if (!post.address.isNullOrEmpty()) {
                                        Text(text = post.address!!, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }


                            if (!post.mediaUrls.isNullOrEmpty()) {
                                AsyncImage(
                                    model = post.mediaUrls!!.first(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.8f)
                                        .background(Color(0xFFF9F9F9)),
                                    contentScale = ContentScale.Crop
                                )
                            }


                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { }) { Icon(Icons.Outlined.FavoriteBorder, null, Modifier.size(28.dp)) }
                                IconButton(onClick = { }) { Icon(Icons.Outlined.ChatBubbleOutline, null, Modifier.size(26.dp)) }
                                Spacer(modifier = Modifier.weight(1f))
                            }


                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 15.dp)
                            ) {
                                Text(
                                    text = "${post.likeCount ?: 0} beğenme",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                if (!post.description.isNullOrEmpty()) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                                append(post.user?.nickname ?: "kullanici")
                                            }
                                            append(" ")
                                            append(post.description!!)
                                        },
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = post.createdAt?.uppercase() ?: "",
                                    fontSize = 10.sp,
                                    color = Color.LightGray,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(50.dp))
                        }
                    }
                }
            }
        }
    }


    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.LightGray) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, top = 8.dp)
            ) {
                ListItem(
                    headlineContent = { Text("Gönderiyi Düzenle", fontWeight = FontWeight.Medium) },
                    leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showSheet = false

                        Toast.makeText(context, "Düzenleme açılıyor...", Toast.LENGTH_SHORT).show()
                    }
                )
                ListItem(
                    headlineContent = { Text("Gönderiyi Sil", color = Color.Red, fontWeight = FontWeight.Medium) },
                    leadingContent = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) },
                    modifier = Modifier.clickable {
                        showSheet = false
                        showDeleteDialog = true
                    }
                )
            }
        }
    }


    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Gönderiyi Sil") },
            text = { Text("Bu gönderiyi silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false

                        Toast.makeText(context, "Siliniyor...", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Sil", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Vazgeç", color = Color.Black)
                }
            },
            containerColor = Color.White
        )
    }
}