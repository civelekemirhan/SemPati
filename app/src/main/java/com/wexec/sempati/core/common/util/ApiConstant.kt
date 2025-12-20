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
    }

    object User {
        const val ME = "api/v1/users/me"
        const val PATCH_ME = "api/v1/users/me"

        const val GET_USER_BY_ID = "/api/v1/users/{userId}"

        const val GET_POST_BY_ID ="/api/v1/posts/{postId}"
    }

    object Post {
        const val BASE = "api/v1/posts"
        const val NEARBY = "api/v1/posts/nearby"

        const val BY_USER = "api/v1/posts/user/{userId}"

        const val ADD_COMMENT = "api/v1/posts/{postId}/comments"
        const val TOGGLE_LIKE = "api/v1/posts/{postId}/like"
    }

    object Chat {
        const val HISTORY = "api/v1/chat/history/{userId}"

        const val UPLOAD = "api/v1/chat/upload"

        const val SUBSCRIBE_QUEUE = "/user/queue/messages"
        const val PUBLISH_DESTINATION = "/app/chat"
    }

    object Pet {
        const val ADD = "api/v1/pets"
        const val GET_MY_PETS = "api/v1/users/myPets"
        const val GET_PET_BY_ID = "api/v1/pets/%d"
        const val GET_PET_POSTS = "/api/v1/pets/{petId}/posts"
        const val PATCH_PET_BY_ID = "api/v1/pets/%d"

    }
}