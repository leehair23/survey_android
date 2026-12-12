package com.example.kotline_pr.data_access.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.kotline_pr.data_access.local.OptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OptionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(options: List<OptionEntity>)

    @Query("SELECT * FROM options WHERE questionId = :questionId ORDER BY orderIndex ASC")
    fun getOptionsForQuestion(questionId: String): Flow<List<OptionEntity>>
}