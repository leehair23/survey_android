package com.example.kotline_pr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kotline_pr.global.EventManager
import com.example.kotline_pr.ui.auth.sign_in.SignInScreen
import com.example.kotline_pr.ui.auth.sign_up.SignUpScreen
import com.example.kotline_pr.ui.components.not_found.NotFoundScreen
import com.example.kotline_pr.ui.components.splash_screen.SplashScreen
import com.example.kotline_pr.ui.navigation.Routes
import com.example.kotline_pr.ui.profiles.profile.ProfileScreen
import com.example.kotline_pr.ui.profiles.update.ProfileUpdateScreen
import com.example.kotline_pr.ui.survey.creation.SurveyCreateScreen
import com.example.kotline_pr.ui.survey.detail.SurveyDetailScreen
import com.example.kotline_pr.ui.survey.list.SurveyListScreen
import com.example.kotline_pr.ui.survey.update.SurveyUpdateScreen
import com.example.kotline_pr.ui.theme.Kotline_prTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var eventManager: EventManager

    // Add any unimplemented routes here.
    // They will automatically display NotFoundScreen.
    private val unimplementedRoutes = listOf(
        Routes.STATISTICS,
        Routes.FORGOT_PASSWORD,
        // Add more routes here in the future.
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Kotline_prTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val snackbarHostState = remember {
                        SnackbarHostState()
                    }
                    // Listen for global snackbar events.
                    LaunchedEffect(Unit) {
                        eventManager.snackbarMessage.collect { message ->
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                    Scaffold(
                        snackbarHost = {
                            SnackbarHost(snackbarHostState)
                        }
                    ) { paddingValues ->

                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            composable(Routes.SPLASH) {
                                SplashScreen(navController)
                            }
                            composable(Routes.SIGN_IN) {
                                SignInScreen(navController)
                            }
                            composable(Routes.SIGN_UP) {
                                SignUpScreen(navController)
                            }
                            composable(Routes.SURVEY_LIST) {
                                SurveyListScreen(navController)
                            }
                            composable(Routes.SURVEY_CREATE) {
                                SurveyCreateScreen(navController)
                            }
                            composable(
                                route = Routes.SURVEY_DETAIL,
                                arguments = listOf(
                                    navArgument("surveyId") {
                                        type = NavType.StringType
                                    }
                                )
                            ) {
                                SurveyDetailScreen(
                                    navController = navController
                                )
                            }
                            composable(
                                route = Routes.SURVEY_UPDATE,
                                arguments = listOf(
                                    navArgument("surveyId") {
                                        type = NavType.StringType
                                    }
                                )
                            ) {
                                SurveyUpdateScreen(
                                    navController = navController
                                )
                            }
                            composable(Routes.PROFILE) {
                                ProfileScreen(navController)
                            }
                            composable(Routes.PROFILE_UPDATE) {
                                ProfileUpdateScreen(navController)
                            }
                            // Automatically register every route
                            // in unimplementedRoutes.
                            unimplementedRoutes.forEach { route ->
                                composable(route = route) {
                                    NotFoundScreen(
                                        navController = navController,
                                        missingRoute = route
                                    )
                                }
                            }
                            composable(
                                route = Routes.NOT_FOUND,
                                arguments = listOf(
                                    navArgument("missingRoute") {
                                        type = NavType.StringType
                                    }
                                )
                            ) { backStackEntry ->

                                NotFoundScreen(
                                    navController = navController,
                                    missingRoute = backStackEntry
                                        .arguments
                                        ?.getString("missingRoute")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}