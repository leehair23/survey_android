package com.example.kotline_pr.ui.components.not_found

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.kotline_pr.ui.navigation.Routes

@Composable
fun NotFoundScreen(
    navController: NavController,
    missingRoute: String? = null
) {
    // Authentication-related unimplemented routes.
    // Add more authentication routes here in the future.
    val authRoutes = setOf(
        Routes.FORGOT_PASSWORD,
    )

    val isAuthRoute = missingRoute in authRoutes

    // Determine the return destination.
    val backRoute = if (isAuthRoute) {
        Routes.SIGN_IN
    } else {
        Routes.SURVEY_LIST
    }

    // Determine the button label.
    val backButtonText = if (isAuthRoute) {
        "Back to Sign In"
    } else {
        "Back to Survey List"
    }

    // Format the route name for display.
    val pageName = missingRoute?.replace("_", " ")

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🚧",
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Under Construction",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (pageName != null) {
                    "The page '$pageName' is not available yet."
                } else {
                    "This feature is coming soon."
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    // Return to the existing destination if possible.
                    val popped = navController.popBackStack(
                        route = backRoute,
                        inclusive = false
                    )

                    // If the destination is not in the back stack,
                    // navigate to it and clear previous destinations.
                    if (!popped) {
                        navController.navigate(
                            if (isAuthRoute) Routes.SIGN_IN
                            else Routes.SPLASH
                        ) {
                            popUpTo(navController.graph.id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(backButtonText)
            }
        }
    }
}