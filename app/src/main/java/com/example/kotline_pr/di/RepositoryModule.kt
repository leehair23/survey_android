package com.example.kotline_pr.di

import com.example.kotline_pr.data_access.repository.OptionRepositoryImpl
import com.example.kotline_pr.data_access.repository.QuestionRepositoryImpl
import com.example.kotline_pr.data_access.repository.SurveyRepositoryImpl
import com.example.kotline_pr.domain.repository.OptionRepository
import com.example.kotline_pr.domain.repository.QuestionRepository
import com.example.kotline_pr.domain.repository.SurveyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    // Using Binds here as an implementation
    // @Binds just tells Hilt: "Whenever someone asks for SurveyRepository,
    // give them SurveyRepositoryImpl." It's cleaner and more efficient.
    @Binds
    @Singleton
    abstract fun bindSurveyRepository(
        surveyRepositoryImpl: SurveyRepositoryImpl
    ): SurveyRepository

    @Binds
    @Singleton
    abstract fun bindQuestionRepository(
        questionRepositoryImpl: QuestionRepositoryImpl
    ): QuestionRepository

    @Binds
    @Singleton
    abstract fun bindOptionRepository(
        optionRepositoryImpl: OptionRepositoryImpl
    ): OptionRepository
}