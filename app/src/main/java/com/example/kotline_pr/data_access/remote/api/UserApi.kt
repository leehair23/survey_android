package com.example.kotline_pr.data_access.remote.api

import com.example.kotline_pr.data_access.remote.ApiRoutes
import com.example.kotline_pr.data_access.remote.dto.AuthResponse
import com.example.kotline_pr.data_access.remote.dto.BaseResponse
import com.example.kotline_pr.data_access.remote.dto.UpdateProfileRequestDto
import com.example.kotline_pr.data_access.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT

interface UserApi {
    @GET(ApiRoutes.USERS_ME)
    suspend fun getMe(): Response<BaseResponse<UserDto>>

    @DELETE(ApiRoutes.USERS_ME)
    suspend fun deleteProfile(): Response<BaseResponse<Unit>>

    @PUT(ApiRoutes.USERS_ME)
    suspend fun updateProfile(@Body request: UpdateProfileRequestDto): Response<BaseResponse<AuthResponse>>

}