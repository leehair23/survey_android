package com.example.kotline_pr.ui.survey.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kotline_pr.domain.model.QuestionType
import com.example.kotline_pr.ui.survey.creation.QuestionFormState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuestionFormCard(
    index: Int,
    question: QuestionFormState,
    isLoading: Boolean,
    onTextChange: (String) -> Unit,
    onTypeChange: (QuestionType) -> Unit,
    onDeleteQuestion: () -> Unit,
    onOptionTextChange: (String, String) -> Unit,
    onAddOption: () -> Unit,
    onDeleteOption: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Question ${index + 1}", fontWeight = FontWeight.Bold)
                IconButton(onClick = onDeleteQuestion, enabled = !isLoading) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Question", tint = MaterialTheme.colorScheme.error)
                }
            }

            OutlinedTextField(
                value = question.text,
                onValueChange = onTextChange,
                label = { Text("Question Text") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Question Type:", style = MaterialTheme.typography.bodyMedium)

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp), // Better spacing
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                QuestionType.entries.forEach { type ->
                    FilterChip(
                        selected = question.type == type,
                        onClick = { onTypeChange(type) },
                        label = {
                            // Optional: Make the text look nicer
                            Text(type.name.replace("_", " "), style = MaterialTheme.typography.labelMedium)
                        },
                        enabled = !isLoading
                    )
                }
            }

            // Options Section (Only show if type is SINGLE_CHOICE or MULTIPLE_CHOICE)
            if (question.type == QuestionType.SINGLE_CHOICE || question.type == QuestionType.MULTIPLE_CHOICE) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Options:", style = MaterialTheme.typography.bodyMedium)

                question.options.forEach { option ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = option.text,
                            onValueChange = { onOptionTextChange(option.id, it) },
                            placeholder = { Text("Option text") },
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading
                        )
                        IconButton(onClick = { onDeleteOption(option.id) }, enabled = !isLoading) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Option")
                        }
                    }
                }

                TextButton(onClick = onAddOption, enabled = !isLoading) {
                    Text("+ Add Option")
                }
            } else if (question.type == QuestionType.RATING) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Note: Rating questions will automatically be generated as 1 to 10 stars.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Note: Text Answer questions do not require options.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
