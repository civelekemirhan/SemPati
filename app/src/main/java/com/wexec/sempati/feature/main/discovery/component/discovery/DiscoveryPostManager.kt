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
        onPetClick: (Long) -> Unit = {},
        onLikeClick: (Long) -> Unit = {},
        onCommentClick: (Long) -> Unit = {},
        onLikeCountClick: (Long) -> Unit = {}
    ) {
        val selectedType = PostType.entries.find {
            it.name.equals(post.type, ignoreCase = true)
        } ?: PostType.NORMAL

        val iconSelector: Int = UserIcon.entries
            .find { it.displayName == post.user?.profileIcon }
            ?.iconResId ?: R.drawable.anonim

        val userName = post.user?.nickname ?: "Anonim"
        val mediaUrls = post.mediaUrls ?: emptyList()
        val description = post.description ?: ""

        val pets = post.taggedPets ?: emptyList()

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
                    onProfileClick = { post.user?.id?.let { onProfileClick(it) } },
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } },
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onLikeCountClick = { post.id?.let { onLikeCountClick(it) } }
                )
            }

            PostType.LOST -> {
                DiscoveryLostPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    mediaUrls = mediaUrls,
                    pets = pets,
                    description = description,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = post.isLiked,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onPetClick = onPetClick,
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } },
                    onLikeCountClick = { post.id?.let { onLikeCountClick(it) } },
                    onProfileClick = { post.user?.id?.let { onProfileClick(it) } },
                )
            }

            PostType.ADOPTION -> {
                AdoptionPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    mediaUrls = mediaUrls,
                    pets = pets,
                    description = description,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = post.isLiked,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onPetClick = onPetClick,
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } },
                    onLikeCountClick = { post.id?.let { onLikeCountClick(it) } },
                    onProfileClick = { post.user?.id?.let { onProfileClick(it) } },
                )
            }

            PostType.CARETAKER -> {
                CaretakerRequestPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    mediaUrls = mediaUrls,
                    pets = pets,
                    description = description,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = post.isLiked,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onPetClick = onPetClick,
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } },
                    onLikeCountClick = { post.id?.let { onLikeCountClick(it) } },
                    onProfileClick = { post.user?.id?.let { onProfileClick(it) } },
                )
            }
        }
    }
}
enum class PostType { NORMAL, LOST, ADOPTION, CARETAKER }


