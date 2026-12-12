package com.example.kotline_pr.domain.repository

import com.example.kotline_pr.data_access.local.OptionEntity
import kotlinx.coroutines.flow.Flow

interface OptionRepository {
    fun getOptionsForQuestion(questionId: String): Flow<List<OptionEntity>>
    suspend fun saveOptions(options: List<OptionEntity>)
}