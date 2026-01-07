package com.wexec.sempati.feature.main.discovery.component.discovery

import androidx.compose.runtime.Composable
import com.wexec.sempati.R
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.UserIcon

object DiscoveryPostManager {

    @Composable
    fun PostCard(
        post: PostItem,
        onDmClick: (Long) -> Unit = {},
        onProfileClick: (Long) -> Unit = {},
        onPostClick: (Long) -> Unit = {},
        onLikeClick: (Long) -> Unit = {},
        onCommentClick: (Long) -> Unit = {}
    ) {
        // Post tipini belirle (Büyük/Küçük harf duyarlılığını kaldırarak)
        val selectedType = PostType.entries.find {
            it.name.equals(post.type, ignoreCase = true)
        } ?: PostType.NORMAL

        // Kullanıcı ikonunu belirle
        val iconSelector: Int = UserIcon.entries
            .find { it.displayName == post.user?.profileIcon }
            ?.iconResId ?: R.drawable.anonim

        // Null-safe değişkenler
        val userName = post.user?.nickname ?: "Anonim"
        val mediaUrls = post.mediaUrls ?: emptyList()
        val description = post.description ?: ""

        // Diğer tipler için varsayılan değerler (İstersen bunları da post objesinden çekebilirsin)
        val animalName = "Dostumuz"
        val animalAge = "-"
        val animalBreed = "Belirsiz"

        when (selectedType) {
            PostType.NORMAL -> {
                DiscoveryPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    mediaUrls = mediaUrls,
                    description = description,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = post.isLiked,
                    // 🔥 GÜNCELLENEN KISIMLAR BURADA 🔥
                    onProfileClick = { post.user?.id?.let { onProfileClick(it) } }, // Profil tıklama
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } },
                    onDmClick = { post.id?.let { onDmClick(it) } } // DM Tıklama
                )
            }

            PostType.LOST -> {
                DiscoveryLostPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    animalName = animalName,
                    mediaUrls = mediaUrls,
                    description = description,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = post.isLiked,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onAnimalClick = { post.id?.let { onPostClick(it) } },
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } }
                )
            }

            PostType.ADOPTION -> {
                AdoptionPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    animalName = animalName,
                    mediaUrls = mediaUrls,
                    adoptionDescription = description,
                    animalAge = animalAge,
                    animalBreed = animalBreed,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = post.isLiked,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onAnimalClick = { post.id?.let { onPostClick(it) } },
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } }
                )
            }

            PostType.CARETAKER -> {
                CaretakerRequestPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    animalName = animalName,
                    mediaUrls = mediaUrls,
                    requestDescription = description,
                    animalAge = animalAge,
                    animalBreed = animalBreed,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = post.isLiked,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onAnimalClick = { post.id?.let { onPostClick(it) } },
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } }
                )
            }
        }
    }
}

// Enum sınıfını da dosyanın altında veya ayrı bir dosyada tutabilirsin
enum class PostType { NORMAL, LOST, ADOPTION, CARETAKER }