package com.wexec.sempati.feature.main.discovery.component.reels

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.feature.main.discovery.component.discovery.PostType

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainReelsScreen(
    postList: List<PostItem>,
    onCloseClick: () -> Unit,
    onLikeClick: (Long) -> Unit,    // Yeni Parametre
    onCommentClick: (Long) -> Unit, // Yeni Parametre
    onDmClick: (Long) -> Unit       // Yeni Parametre
) {
    val pagerState = rememberPagerState(pageCount = { postList.size })

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val post = postList[page]
                val isCurrentPage = pagerState.currentPage == page

                val selectedType = PostType.entries.find {
                    it.name.equals(post.type, ignoreCase = true)
                } ?: PostType.NORMAL

                val iconSelector: Int = UserIcon.entries
                    .find { it.displayName == post.user?.profileIcon }
                    ?.iconResId ?: R.drawable.anonim

                // Tüm layoutlar artık GenericReelLayout kullanıyor, sadece içindeki text değişiyor.
                GenericReelLayout(
                    post = post,
                    isCurrentPage = isCurrentPage,
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } },
                    onDmClick = { post.id?.let { onDmClick(it) } }
                ) {
                    // Tipe göre metin içeriğini belirle
                    when (selectedType) {
                        PostType.LOST -> {
                            AnimalReelContent(
                                profileImage = iconSelector,
                                userName = post.user?.nickname ?: "Anonim",
                                description = post.description ?: "",
                                animalName = "KAYIP", // Başlık olarak kullandık
                                features = listOf(
                                    Pair(
                                        R.drawable.ic_launcher_background,
                                        "Son Konum"
                                    )
                                )
                            )
                        }

                        PostType.ADOPTION -> {
                            AnimalReelContent(
                                profileImage = iconSelector,
                                userName = post.user?.nickname ?: "Anonim",
                                description = post.description ?: "",
                                animalName = "SAHİPLEN",
                                features = listOf(
                                    Pair(R.drawable.takvimicon, "Yaş: -"),
                                    Pair(R.drawable.catanddogicon, "Tür: -")
                                )
                            )
                        }

                        PostType.CARETAKER -> {
                            AnimalReelContent(
                                profileImage = iconSelector,
                                userName = post.user?.nickname ?: "Anonim",
                                description = post.description ?: "",
                                animalName = "BAKICI",
                                features = listOf(Pair(R.drawable.noteicon, "Notlar"))
                            )
                        }

                        PostType.NORMAL -> {
                            StandartReelContent(
                                profileImage = iconSelector,
                                userName = post.user?.nickname ?: "Anonim",
                                description = post.description ?: ""
                            )
                        }
                    }
                }
            }

            // KAPAT BUTONU (Sol Üst)
            // Altındaki Sempativi logosu silindi.
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Kapat",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart) // Sol üst
                    .padding(start = 16.dp, top = 40.dp) // Status bar payı
                    .size(32.dp)
                    .clickable { onCloseClick() }
            )
        }
    }
}