package com.example.kotline_pr.data_access.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.kotline_pr.data_access.local.dao.OptionDao
import com.example.kotline_pr.data_access.local.dao.QuestionDao
import com.example.kotline_pr.data_access.local.dao.SurveyDao

@Database(
    entities = [SurveyEntity::class, QuestionEntity::class, OptionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabaseRoom: RoomDatabase() {
    abstract fun surveyDao(): SurveyDao
    abstract fun questionDao(): QuestionDao
    abstract fun optionDao(): OptionDao
}