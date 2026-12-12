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

    @Inject lateinit var eventManager: EventManager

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
                    val snackbarHostState = remember { SnackbarHostState() }

                    // Listen for global snackbar events
                    LaunchedEffect(Unit) {
                        eventManager.snackbarMessage.collect { message ->
                            snackbarHostState.showSnackbar(message)
                        }
                    }

                    // Wrap NavHost in a Scaffold for the Snackbar
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { paddingValues ->
                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH,
                            modifier = Modifier.padding(paddingValues)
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
                            ) { _ ->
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
                            ) { _ ->
                                SurveyUpdateScreen(
                                    navController = navController,
                                )
                            }

                            composable(Routes.PROFILE) {
                                ProfileScreen(navController)
                            }

                            composable(Routes.PROFILE_UPDATE) {
                                ProfileUpdateScreen(navController)
                            }
                            composable(
                                route = "{wildcardRoute}",
                                arguments = listOf(navArgument("wildcardRoute") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val missingRoute = backStackEntry.arguments?.getString("wildcardRoute")
                                val knownRoutes = listOf(
                                    Routes.SPLASH,
                                    Routes.SIGN_IN,
                                    Routes.SIGN_UP,
                                    Routes.SURVEY_LIST,
                                    Routes.SURVEY_CREATE,
                                    Routes.SURVEY_DETAIL,
                                    Routes.SURVEY_UPDATE,
                                    Routes.PROFILE,
                                    Routes.PROFILE_UPDATE
                                )
                                if (missingRoute in knownRoutes) {
                                    // Do nothing, let the NavHost handle it if route is known
                                } else {
                                    NotFoundScreen(
                                        navController = navController,
                                        missingRoute = missingRoute
                                    )
                                }
                            }

                         /* end here */

                        }
                    }
                }
            }
        }
    }
}
