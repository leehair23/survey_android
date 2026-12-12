package com.example.kotline_pr.data_access.remote.api

import com.example.kotline_pr.data_access.remote.ApiRoutes
import com.example.kotline_pr.data_access.remote.dto.BaseResponse
import com.example.kotline_pr.data_access.remote.dto.SurveyCreateRequestDto
import com.example.kotline_pr.data_access.remote.dto.SurveyDto
import com.example.kotline_pr.data_access.remote.dto.VoteRequestDto
import com.example.kotline_pr.data_access.remote.dto.VoteResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SurveyApi {
    // For normal users
    @GET(ApiRoutes.SURVEYS)
    suspend fun getAvailableSurveys(): Response<BaseResponse<List<SurveyDto>>>

    @GET(ApiRoutes.SURVEY_BY_ID)
    suspend fun getSurveyById(@Path("id") id: String): Response<BaseResponse<SurveyDto>>

    // For ADMINS only
    @GET(ApiRoutes.SURVEY_LIST_ADMIN)
    suspend fun getAllSurveysForAdmin(): Response<BaseResponse<List<SurveyDto>>>

    @DELETE(ApiRoutes.SURVEY_BY_ID)
    suspend fun deleteSurvey(@Path("id") id: String): Response<BaseResponse<Void>>

    @POST(ApiRoutes.SURVEYS)
    suspend fun createSurvey(@Body request: SurveyCreateRequestDto): Response<BaseResponse<SurveyDto>>

    @POST(ApiRoutes.VOTES)
    suspend fun castVote(@Body request: VoteRequestDto): Response<BaseResponse<VoteResponseDto>>

    @PUT(ApiRoutes.SURVEY_BY_ID)
    suspend fun updateSurvey(
        @Path("id") surveyId: String,
        @Body request: SurveyCreateRequestDto
    ): Response<BaseResponse<SurveyDto>>

}