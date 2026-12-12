package com.example.kotline_pr.ui.components.splash_screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.kotline_pr.ui.navigation.Routes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    navController: NavController,
    vModel: SplashViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        // Trigger check only once, avoid repeated calls due to recomposition
        vModel.checkSession { isValid ->
            val targetRoute = if (isValid) Routes.SURVEY_LIST else Routes.SIGN_IN
            scope.launch(Dispatchers.Main) {
                navController.navigate(targetRoute) {
                    // Pop the Splash screen off the stack so user can't go back to it
                    popUpTo(Routes.SPLASH) {
                        inclusive = true
                    }
                    // Prevent multiple rapid clicks/navigations
                    launchSingleTop = true
                }
            }

        }
    }

    // Loading indicator while checking
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}