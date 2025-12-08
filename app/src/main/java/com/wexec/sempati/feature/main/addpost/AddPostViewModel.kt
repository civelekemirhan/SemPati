package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.core.common.CoreViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddPostViewModel @Inject constructor(
    private val addPostRepository: AddPostRepository
) : CoreViewModel<AddPostDataState, AddPostIntent>(AddPostDataState()) {
    override suspend fun handleIntent(intent: AddPostIntent) {
        TODO("Not yet implemented")
    }
}