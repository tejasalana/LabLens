package com.codesudoku.lablens.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.codesudoku.lablens.ui.dashboard.DashboardScreen
import com.codesudoku.lablens.ui.profiles.ProfileSelectionScreen
import com.codesudoku.lablens.ui.records.RecordsScreen
import com.codesudoku.lablens.ui.upload.UploadScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.ProfileSelection.route) {

        composable(Screen.ProfileSelection.route) {
            ProfileSelectionScreen(
                onProfileSelected = { profileId ->
                    navController.navigate(Screen.Dashboard.createRoute(profileId))
                }
            )
        }

        composable(
            route = Screen.Dashboard.route,
            arguments = listOf(navArgument("profileId") { type = NavType.LongType })
        ) {
            DashboardScreen(
                onNavigateToRecords = { profileId ->
                    navController.navigate(Screen.Records.createRoute(profileId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Records.route,
            arguments = listOf(navArgument("profileId") { type = NavType.LongType })
        ) {
            RecordsScreen(
                onUploadClick = { profileId ->
                    navController.navigate(Screen.Upload.createRoute(profileId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Upload.route,
            arguments = listOf(navArgument("profileId") { type = NavType.LongType })
        ) {
            UploadScreen(
                onSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

