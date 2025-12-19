package com.wexec.sempati.feature.main.profile

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.core.common.model.UserDto

interface ProfileRepository {
    suspend fun getMe(): BaseResponse<UserDto>

    suspend fun patchMe(
        patchUserRequest: PatchUserRequest
    ): BaseResponse<UserDto>


    suspend fun getUserProfileById(
        userId: Int
    ): BaseResponse<UserDto>

}