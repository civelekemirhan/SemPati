package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.core.common.api.AddPostApiService
import javax.inject.Inject

class AddPostRepositoryImpl @Inject constructor(
    private val apiService: AddPostApiService
) : AddPostRepository {

}