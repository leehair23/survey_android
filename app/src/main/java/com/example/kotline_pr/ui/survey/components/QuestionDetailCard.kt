package com.example.kotline_pr.ui.survey.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotline_pr.domain.model.QuestionType
import com.example.kotline_pr.ui.survey.detail.QuestionDetailItem


@Composable
fun QuestionDetailCard(
    question: QuestionDetailItem,
    currentAnswer: List<String>,
    onAnswerChange: (List<String>) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = question.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (question.type) {

                QuestionType.SINGLE_CHOICE -> {
                    question.options.forEach { option ->
                        val isSelected = currentAnswer.firstOrNull() == option.id

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAnswerChange(listOf(option.id))
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    onAnswerChange(listOf(option.id))
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(option.text)
                        }
                    }
                }

                QuestionType.MULTIPLE_CHOICE -> {
                    question.options.forEach { option ->
                        val isSelected = option.id in currentAnswer

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val updatedAnswers =
                                        if (isSelected) {
                                            currentAnswer - option.id
                                        } else {
                                            currentAnswer + option.id
                                        }

                                    onAnswerChange(updatedAnswers)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    val updatedAnswers =
                                        if (checked) {
                                            currentAnswer + option.id
                                        } else {
                                            currentAnswer - option.id
                                        }

                                    onAnswerChange(updatedAnswers)
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(option.text)
                        }
                    }
                }

                QuestionType.TEXT_ANSWER -> {
                    OutlinedTextField(
                        value = currentAnswer.firstOrNull().orEmpty(),
                        onValueChange = { answer ->
                            onAnswerChange(listOf(answer))
                        },
                        placeholder = {
                            Text("Type your answer here...")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }

                QuestionType.RATING -> {
                    Text(
                        text = "Rating (1-10)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Replaced Row with FlowRow
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp), // Small space between stars
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..10).forEach { rating ->
                            val isSelected = currentAnswer.firstOrNull() == rating.toString()

                            Surface(
                                onClick = { onAnswerChange(listOf(rating.toString())) },
                                shape = RoundedCornerShape(4.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                }
                            ) {
                                Text(
                                    text = "⭐ $rating",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

