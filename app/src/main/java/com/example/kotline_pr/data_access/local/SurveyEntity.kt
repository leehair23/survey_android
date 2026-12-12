package com.example.kotline_pr.data_access.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.kotline_pr.domain.model.SurveyStatus
import java.util.UUID

@Entity(tableName = "surveys")
data class SurveyEntity(
    @PrimaryKey val id: String  = UUID.randomUUID().toString(),
    val ownerId: String,
    val title: String,
    val description: String?,
    val status: SurveyStatus,
    val publishedAt: String?, // Storing as String (ISO-8601) for simplicity
    val deletedAt: String?,
    val createdAt: String,
    val updatedAt: String

)
