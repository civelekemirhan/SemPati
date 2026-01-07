package com.wexec.sempati.core.common.util

import com.wexec.sempati.BuildConfig

object ApiConstants {

    private const val IS_LOCAL = false

    // Retrofit için seçilen ana URL
    val BASE_URL = BuildConfig.BASE_URL

    val SOCKET_URL = "wss://sempati-backend.azurewebsites.net/ws"


    object Auth {
        const val REGISTER = "api/v1/auth/register"
        const val LOGIN = "api/v1/auth/login"
        const val VERIFY = "api/v1/auth/verify"
        const val REFRESH_TOKEN = "api/v1/auth/refresh-token"

        const val VERIFY_RESET_CODE = "api/v1/auth/verify-reset-code"
        const val FORGOT_PASSWORD = "api/v1/auth/forgot-password"
        const val RESET_PASSWORD = "api/v1/auth/reset-password"

        const val FCM_TOKEN = "api/v1/users/fcm-token"
    }

    object User {
        const val ME = "api/v1/users/me"
        const val PATCH_ME = "api/v1/users/me"
        const val GET_USER_BY_ID = "/api/v1/users/{userId}"
        const val GET_POST_BY_ID ="/api/v1/posts/{postId}"
        const val DELETE_USER = "/api/v1/users/me"
        const val PATCH_PASSWORD = "api/v1/users/change-password"
    }

    object Post {
        const val BASE = "api/v1/posts"
        const val NEARBY = "api/v1/posts/nearby"

        const val BY_USER = "api/v1/posts/user/{userId}"

        const val DELETE_POST = "api/v1/posts/{postId}"

        const val ADD_COMMENT = "api/v1/posts/{postId}/comments"

        const val DELETE_COMMENT = "/api/v1/posts/comments/{commentId}"
        const val TOGGLE_LIKE = "api/v1/posts/{postId}/like"
    }

    object Chat {
        const val HISTORY = "api/v1/chat/history/{otherUserId}"
        const val RECENT = "api/v1/chat/recent"
        const val DELETE_MESSAGE = "/api/v1/chat/message/{messageId}"
        const val BLOCK_USER = "/api/v1/users/{userId}/block"

        const val BLOCK_USER_LIST = "api/v1/users/blocked"

        const val DELETE_CHAT_FROM_RECENT = "/api/v1/chat/{chatId}"

    }

    object Pet {
        const val ADD = "api/v1/pets"
        const val GET_MY_PETS = "api/v1/users/myPets"
        const val DELETE_PET = "/api/v1/pets/{petId}"
        const val UPDATE_PET = "/api/v1/pets/{petId}"
        const val GET_PET_BY_ID = "/api/v1/pets/{petId}"
        const val GET_PET_POSTS = "/api/v1/pets/{petId}/posts"
        const val PATCH_PET_BY_ID = "api/v1/pets/%d"

    }
}