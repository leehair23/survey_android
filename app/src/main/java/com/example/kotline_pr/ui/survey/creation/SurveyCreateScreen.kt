package com.example.kotline_pr.ui.survey.creation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kotline_pr.domain.model.SurveyStatus
import com.example.kotline_pr.ui.navigation.Routes
import com.example.kotline_pr.ui.survey.components.QuestionFormCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyCreateScreen(
    navController: NavController,
    viewModel: SurveyCreateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            // Navigate back to the Survey List
            navController.navigate(Routes.SURVEY_LIST) {
                // Remove the Create screen from the backstack so pressing "Back"
                // from the list doesn't return to the filled-out form
                popUpTo(Routes.SURVEY_LIST) { inclusive = true }
            }
        }
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Create New Survey", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // --- Survey Details ---
        OutlinedTextField(
            value = uiState.title,
            onValueChange = { viewModel.onTitleChange(it) },
            label = { Text("Survey Title") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isLoading
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.description,
            onValueChange = { viewModel.onDescriptionChange(it) },
            label = { Text("Description (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            enabled = !uiState.isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Status Selection ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Publish immediately?")
            Spacer(modifier = Modifier.width(16.dp))
            Switch(
                checked = uiState.status.name == "PUBLISHED",
                onCheckedChange = { isPublished ->
                    viewModel.onStatusChange(if (isPublished) SurveyStatus.PUBLISHED else SurveyStatus.DRAFT)
                },
                enabled = !uiState.isLoading
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(24.dp))

        // --- Questions List ---
        Text("Questions", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        uiState.questions.forEachIndexed { index, question ->
            QuestionFormCard(
                index = index,
                question = question,
                isLoading = uiState.isLoading,
                onTextChange = { viewModel.onQuestionTextChange(question.id, it) },
                onTypeChange = { viewModel.onQuestionTypeChange(question.id, it) },
                onDeleteQuestion = { viewModel.removeQuestion(question.id) },
                onOptionTextChange = { optionId, text -> viewModel.onOptionTextChange(question.id, optionId, text) },
                onAddOption = { viewModel.addOption(question.id) },
                onDeleteOption = { optionId -> viewModel.removeOption(question.id, optionId) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Add Question Button
        OutlinedButton(
            onClick = { viewModel.addQuestion() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isLoading
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Question")
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Error Message
        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Submit Button
        Button(
            onClick = { viewModel.createSurvey() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text("Create Survey")
            }
        }

        // Add some padding at the bottom to ensure the button isn't hidden by the keyboard
        Spacer(modifier = Modifier.height(32.dp))
    }
}

