package com.example.kotline_pr.data_access.remote.api

import com.example.kotline_pr.data_access.remote.ApiRoutes
import com.example.kotline_pr.data_access.remote.dto.AuthResponse
import com.example.kotline_pr.data_access.remote.dto.BaseResponse
import com.example.kotline_pr.data_access.remote.dto.SignInRequestDto
import com.example.kotline_pr.data_access.remote.dto.SignUpRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST(ApiRoutes.SIGN_IN)
    suspend fun signIn(@Body request: SignInRequestDto): Response<BaseResponse<AuthResponse>>

    @POST(ApiRoutes.SIGN_UP)
    suspend fun signUp(@Body request: SignUpRequestDto): Response<BaseResponse<AuthResponse>>

}