package com.wexec.sempati.feature.main.addpost

sealed class AddPostEvent {

    data object PostCreatedSuccessfully : AddPostEvent()
}