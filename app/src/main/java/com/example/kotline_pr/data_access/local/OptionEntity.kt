package com.example.kotline_pr.data_access.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "options",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class OptionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val questionId: String, // FK
    val text: String,
    val voteCount: Int = 0,
    val orderIndex: Int
)
