package com.example.kotline_pr.data_access.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.kotline_pr.domain.model.QuestionType
import java.util.UUID

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = SurveyEntity::class,
            parentColumns = ["id"],
            childColumns = ["surveyId"],
            onDelete = ForeignKey.CASCADE // Mirrors orphanRemoval = true
        )
    ]
)
data class QuestionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val surveyId: String, // FK
    val text: String,
    val type: QuestionType,
    val orderIndex: Int
)
