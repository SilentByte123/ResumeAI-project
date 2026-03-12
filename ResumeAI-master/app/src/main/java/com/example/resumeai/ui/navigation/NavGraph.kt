package com.example.resumeai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.resumeai.ui.screens.AnalysisResultsScreen
import com.example.resumeai.ui.screens.EnhancedResumeScreen
import com.example.resumeai.ui.screens.ExportScreen
import com.example.resumeai.ui.screens.ProfileDetailsScreen
import com.example.resumeai.ui.screens.ResumeInputScreen
import com.example.resumeai.ui.screens.WelcomeScreen
import com.example.resumeai.viewmodel.ResumeViewModel

/**
 * Route definitions for the Resume AI navigation graph.
 */
object Routes {
    const val WELCOME = "welcome"
    const val RESUME_INPUT = "resume_input"
    const val PROFILE_DETAILS = "profile_details"
    const val ANALYSIS_RESULTS = "analysis_results"
    const val ENHANCED_RESUME = "enhanced_resume"
    const val EXPORT = "export"
}

/**
 * Main navigation graph.
 * A single [ResumeViewModel] is shared across all screens (activity-scoped).
 */
@Composable
fun NavGraph() {
    val navController = rememberNavController()
    // Shared ViewModel scoped to activity so all screens see the same state
    val viewModel: ResumeViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        // (A) Welcome Screen
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onGetStarted = { navController.navigate(Routes.RESUME_INPUT) }
            )
        }

        // (B) Resume Input Screen
        composable(Routes.RESUME_INPUT) {
            ResumeInputScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate(Routes.PROFILE_DETAILS) }
            )
        }

        // (C) Profile Details Screen
        composable(Routes.PROFILE_DETAILS) {
            ProfileDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onAnalyze = { navController.navigate(Routes.ANALYSIS_RESULTS) }
            )
        }

        // (D) Analysis Results Screen
        composable(Routes.ANALYSIS_RESULTS) {
            AnalysisResultsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEnhance = { navController.navigate(Routes.ENHANCED_RESUME) }
            )
        }

        // (E) Enhanced Resume Preview Screen
        composable(Routes.ENHANCED_RESUME) {
            EnhancedResumeScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onExport = { navController.navigate(Routes.EXPORT) }
            )
        }

        // (F) Export Screen
        composable(Routes.EXPORT) {
            ExportScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onStartOver = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }
    }
}

