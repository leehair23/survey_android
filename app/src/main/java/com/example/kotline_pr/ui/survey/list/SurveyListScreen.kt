package com.example.kotline_pr.ui.survey.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.kotline_pr.domain.model.UserRole
import com.example.kotline_pr.ui.navigation.Routes
import com.example.kotline_pr.ui.survey.components.SurveyTableRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyListScreen(
    navController: NavController,
    viewModel: SurveyListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isAdmin = uiState.userRole == UserRole.ADMIN

    Scaffold(
        bottomBar = {
            // Bottom Buttons
            BottomAppBar(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                if (isAdmin) {
                    // ADMIN layout
                    Button(
                        onClick = { navController.navigate(Routes.PROFILE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Profile")
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    FilledIconButton(
                        onClick = {
                            navController.navigate(Routes.SURVEY_CREATE)
                        },
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create Survey"
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = {
                            navController.navigate(Routes.STATISTICS)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Statistics")
                    }
                } else {
                    // USER layout
                    Button(
                        onClick = {
                            navController.navigate(Routes.PROFILE)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Profile")
                    }
                }
            }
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
            } else if (uiState.surveys.isEmpty()) {
                Text(
                    text = "No surveys available.",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(uiState.surveys) { index, survey ->
                        SurveyTableRow(
                            index = index + 1,
                            title = survey.title,
                            isAdmin = isAdmin,
                            isDeleting = uiState.deletingSurveyId == survey.id,

                            onRowClick = {
                                navController.navigate(Routes.surveyDetail(survey.id))
                            },
                            onDeleteClick = {
                                viewModel.deleteSurvey(survey.id)
                            },
                            onUpdateClick = {
                                navController.navigate(Routes.surveyUpdate(survey.id))
                            }
                        )
                    }
                }
            }
        }
    }
}
