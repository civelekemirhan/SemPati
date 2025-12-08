package com.wexec.sempati.feature.main.component.discovery

import android.util.Log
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

        val selectedType = PostType.entries.find {
            it.name.equals(post.type, ignoreCase = true)
        } ?: PostType.NORMAL


        val iconSelector: Int = UserIcon.entries
            .find { it.displayName == post.user?.profileIcon }
            ?.iconResId
            ?: R.drawable.anonim

        val userName = post.user?.nickname ?: "Anonim"
        val mediaUrls = post.mediaUrls ?: emptyList()
        val description = post.description ?: ""

        Log.d("PostCard", "Media URLs: $mediaUrls")

        val animalName = "" //post.taggedPetIds
        val animalAge = "-"//post.animalAge ?: "-"
        val animalBreed = "Belirsiz"// post.animalBreed ?: "Belirsiz"

        when (selectedType) {
            PostType.NORMAL -> {
                DiscoveryPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    mediaUrls = mediaUrls,
                    description = description,
                    likeCount = (post.likeCount ?: 0).toString(),
                    commentCount = (post.comments?.size ?: 0).toString(),
                    isLiked = false, // Post modelinde isLiked varsa buraya ekle
                    onProfileClick = { post.user?.id?.let { onProfileClick(it) } },
                    onLikeClick = { post.id?.let { onLikeClick(it) } },
                    onCommentClick = { post.id?.let { onCommentClick(it) } }
                )
            }

            PostType.LOST -> {
                DiscoveryLostPostItem(
                    profileImage = iconSelector,
                    userName = userName,
                    animalName = animalName,
                    mediaUrls = mediaUrls,
                    description = description,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onAnimalClick = { post.id?.let { onPostClick(it) } }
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
                    animalVaccineStatus = "Belirtilmedi", //post.animalVaccineStatus ?: "Belirtilmedi",
                    animalSpayed = "Belirtilmedi",
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onAnimalClick = { post.id?.let { onPostClick(it) } }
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
                    animalNotes = description,
                    onDmClick = { post.id?.let { onDmClick(it) } },
                    onAnimalClick = { post.id?.let { onPostClick(it) } }
                )
            }
        }
    }
}

enum class PostType {
    NORMAL,
    LOST,
    ADOPTION,
    CARETAKER
}