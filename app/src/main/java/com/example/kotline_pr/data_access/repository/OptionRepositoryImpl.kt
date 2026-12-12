package com.example.kotline_pr.data_access.repository

import com.example.kotline_pr.data_access.local.OptionEntity
import com.example.kotline_pr.data_access.local.dao.OptionDao
import com.example.kotline_pr.domain.repository.OptionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class OptionRepositoryImpl @Inject constructor(
    private val optionDao: OptionDao
): OptionRepository {
    override fun getOptionsForQuestion(questionId: String): Flow<List<OptionEntity>> =
        optionDao.getOptionsForQuestion(questionId)

    override suspend fun saveOptions(options: List<OptionEntity>) =
        optionDao.insertOptions(options)
}