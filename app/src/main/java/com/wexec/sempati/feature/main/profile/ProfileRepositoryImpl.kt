package com.wexec.sempati.feature.main.profile

import com.wexec.sempati.core.common.api.ProfileApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.PatchUserPassword
import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.core.common.model.UserDto
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val apiService: ProfileApiService
) : ProfileRepository, CoreRepository() {

    override suspend fun getMe(): BaseResponse<UserDto> {
        return safeApiCall {
            apiService.getMe()
        }
    }

    override suspend fun patchMe(
        patchUserRequest: PatchUserRequest
    ): BaseResponse<UserDto> {
        return safeApiCall {
            apiService.patchMe(
                patchUserRequest
            )
        }
    }

    override suspend fun getUserProfileById(userId: Int): BaseResponse<UserDto> {
        return safeApiCall {
            apiService.getUserProfileById(
                userId
            )
        }
    }

    override suspend fun deleteAccount(): BaseResponse<String> {
        return safeApiCall {
            apiService.deleteUser()
        }
    }

    override suspend fun updateUserPassword(patchUserPassword: PatchUserPassword): BaseResponse<String> {
        return safeApiCall {
            apiService.updatePassword(
                patchUserPassword
            )
        }
    }
}