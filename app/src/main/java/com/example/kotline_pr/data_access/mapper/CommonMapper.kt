package com.example.kotline_pr.data_access.mapper

import androidx.room.TypeConverter
import com.example.kotline_pr.domain.model.QuestionType
import com.example.kotline_pr.domain.model.SurveyStatus
import com.example.kotline_pr.domain.model.UserRole

abstract class CommonMapper<T : Enum<T>>(
    private val enumValues: Array<T>,
    private val defaultValue: T
) {
    @TypeConverter
    fun fromEnum(value: T): String = value.name

    @TypeConverter
    fun toEnum(value: String): T =
        enumValues.firstOrNull { it.name == value } ?: defaultValue
}

class SurveyStatusConverter : CommonMapper<SurveyStatus>(
    enumValues = SurveyStatus.entries.toTypedArray(),
    defaultValue = SurveyStatus.DRAFT
)

class QuestionTypeConverter : CommonMapper<QuestionType>(
    enumValues = QuestionType.entries.toTypedArray(),
    defaultValue = QuestionType.TEXT_ANSWER
)

class UserRoleConverter: CommonMapper<UserRole>(
    enumValues = UserRole.entries.toTypedArray(),
    defaultValue = UserRole.USER
)

// No need to create more as it is for Room, do it later
