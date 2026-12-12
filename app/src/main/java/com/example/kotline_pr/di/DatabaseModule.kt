package com.example.kotline_pr.di

import android.content.Context
import androidx.room.Room
import com.example.kotline_pr.data_access.local.AppDatabaseRoom
import com.example.kotline_pr.data_access.local.dao.OptionDao
import com.example.kotline_pr.data_access.local.dao.QuestionDao
import com.example.kotline_pr.data_access.local.dao.SurveyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/*
 * The DatabaseModule is a Hilt dependency injection module that instructs Hilt how to
 * build and provide Room db and its dao interfaces from ANYWHERE in the app
 */
@Module
@InstallIn(SingletonComponent::class) // DI will live as long as the app is running
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDb(
        // Room needs a global context for locating
        // the app's internal storage directory
        @ApplicationContext ctx: Context
    ): AppDatabaseRoom {
        return Room.databaseBuilder(
            ctx,
            AppDatabaseRoom::class.java,
            "survey_local_db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun provideSurveyDao(database: AppDatabaseRoom): SurveyDao {
        return database.surveyDao()
    }

    @Provides
    fun provideQuestionDao(database: AppDatabaseRoom): QuestionDao {
        return database.questionDao()
    }

    @Provides
    fun provideOptionDao(database: AppDatabaseRoom): OptionDao {
        return database.optionDao()
    }
}