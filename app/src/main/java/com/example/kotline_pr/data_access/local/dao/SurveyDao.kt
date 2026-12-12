package com.example.kotline_pr.data_access.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.kotline_pr.data_access.local.SurveyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SurveyDao {
    // Remember, the Dao here will talk to Room DB, which will support
    // offline-first approach, UI caching

    // Using suspend here for Room to execute the DB ops async
    // on background thread without blocking the main thread
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurvey(survey: SurveyEntity)

    @Query("SELECT * FROM surveys WHERE deletedAt IS NULL")
    fun getAllSurveys(): Flow<List<SurveyEntity>>

    @Query("SELECT * FROM surveys WHERE id = :id AND deletedAt IS NULL")
    suspend fun getSurveyById(id: String): SurveyEntity?

    // Example of soft delete matching BE logic
    @Query("UPDATE surveys SET deletedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteSurvey(id: String, timestamp: String)
}