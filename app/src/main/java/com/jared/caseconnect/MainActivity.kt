/*
 * MainActivity
 *
 * Serves as the single Activity host for CaseConnect and provides the entry
 * point for all Compose-based UI. The Activity itself contains no UI logic
 * and exists only to attach the themed navigation host.
 */
package com.jared.caseconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jared.caseconnect.ui.screens.ContactDeptScreen
import com.jared.caseconnect.ui.screens.HomeScreen
import com.jared.caseconnect.ui.screens.MediaSelectionScreen
import com.jared.caseconnect.ui.screens.MySubmissionsScreen
import com.jared.caseconnect.ui.screens.SubmissionDetailScreen
import com.jared.caseconnect.ui.screens.SubmitScreen
import com.jared.caseconnect.ui.screens.WelcomeScreen
import com.jared.caseconnect.ui.screens.LoginScreen
import com.jared.caseconnect.ui.theme.CaseConnectTheme
import com.jared.caseconnect.viewmodel.SubmissionViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Attaches the Compose UI tree and delegates rendering to the navigation host
        setContent {
            CaseConnectTheme {
                CaseConnectNavHost()
            }
        }
    }
}

/*
 * CaseConnectNavHost
 *
 * Centralizes all navigation for the application so individual screens remain
 * focused on UI concerns only. Navigation follows the linear flow described in
 * the design documents, starting with onboarding and progressing through
 * submission, review, and tracking.
 *
 * A shared SubmissionViewModel is scoped to this host to preserve submission
 * state as users move between screens.
 */
@Composable
private fun CaseConnectNavHost() {
    // Controls navigation state across all composable destinations
    val navController = rememberNavController()
    // Shared ViewModel scoped to the navigation host to retain submission state
    val submissionViewModel: SubmissionViewModel = viewModel()

    // Defines the navigation graph and start destination for the app
    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        // Initial onboarding screen shown when the app is first launched
        composable("welcome") {
            WelcomeScreen(
                onContinue = { navController.navigate("login") }
            )
        }

        // Authentication gate before accessing core application features
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        // Primary hub screen providing access to submission and tracking features
        composable("home") {
            HomeScreen(
                onSubmitMedia = { navController.navigate("media_selection") },
                onMySubmissions = { navController.navigate("my_submissions") },
                onContactDept = { navController.navigate("contact_dept") }
            )
        }

        // Allows users to select and review media prior to submission
        composable("media_selection") {
            MediaSelectionScreen(
                viewModel = submissionViewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate("submit") }
            )
        }

        // Final review step where users add notes and confirm submission
        composable("submit") {
            SubmitScreen(
                viewModel = submissionViewModel,
                onBack = { navController.popBackStack() },
                onSubmit = {
                    // Submission behavior will be coordinated through a ViewModel/repository later.
                    navController.navigate("my_submissions")
                }
            )
        }

        // Displays previously submitted items and their current status
        composable("my_submissions") {
            MySubmissionsScreen(
                viewModel = submissionViewModel,
                onBack = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onOpenSubmission = { navController.navigate("submission_detail") }
            )
        }

        // Shows detailed information for a selected submission
        composable("submission_detail") {
            SubmissionDetailScreen(
                viewModel = submissionViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Provides department contact information and support options
        composable("contact_dept") {
            ContactDeptScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
