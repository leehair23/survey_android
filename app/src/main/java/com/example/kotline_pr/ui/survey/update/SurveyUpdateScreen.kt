package com.example.kotline_pr.ui.survey.update

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kotline_pr.domain.model.SurveyStatus
import com.example.kotline_pr.ui.navigation.Routes
import com.example.kotline_pr.ui.survey.components.QuestionFormCard


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyUpdateScreen(
    navController: NavController,
    viewModel: SurveyUpdateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Navigate back on success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            navController.navigate(Routes.SURVEY_LIST) {
                popUpTo(Routes.SURVEY_LIST) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Update Survey") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.errorMessage != null) {
                Text(
                    text = "Error: ${uiState.errorMessage}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // --- Survey Details ---
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = { viewModel.onTitleChange(it) },
                        label = { Text("Survey Title") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isSubmitting
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = { viewModel.onDescriptionChange(it) },
                        label = { Text("Description (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        enabled = !uiState.isSubmitting
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- Status Selection ---
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Publish immediately?")
                        Spacer(modifier = Modifier.width(16.dp))
                        Switch(
                            checked = uiState.status.name == "PUBLISHED",
                            onCheckedChange = { isPublished ->
                                viewModel.onStatusChange(
                                    if (isPublished) SurveyStatus.PUBLISHED
                                    else SurveyStatus.DRAFT
                                )
                            },
                            enabled = !uiState.isSubmitting
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(24.dp))

                    // --- Questions List ---
                    Text("Questions", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    uiState.questions.forEachIndexed { index, question ->
                        // We reuse the exact same QuestionFormCard from the Create screen!
                        QuestionFormCard(
                            index = index,
                            question = question,
                            isLoading = uiState.isSubmitting,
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
                        enabled = !uiState.isSubmitting
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Question")
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    if (uiState.submitErrorMessage != null) {
                        Text(
                            text = uiState.submitErrorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Submit Button
                    Button(
                        onClick = { viewModel.updateSurvey() },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !uiState.isSubmitting
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("Save Changes")
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
