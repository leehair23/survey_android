package com.example.kotline_pr.data_access.remote

import com.example.kotline_pr.data_access.remote.dto.ErrorResponseDto
import kotlinx.serialization.json.Json
import retrofit2.Response

object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parseError(response: Response<*>): String {
        return try {
            val errorBodyString = response.errorBody()?.string()
            if (!errorBodyString.isNullOrEmpty()) {
                val errorResponse = json.decodeFromString<ErrorResponseDto>(errorBodyString)
                errorResponse.message
            } else {
                "Error: ${response.code()} ${response.message()}"
            }
        } catch (e: Exception) {
            // Fallback if parsing fails
            "Error: ${response.code()} ${response.message()}"
        }
    }

}