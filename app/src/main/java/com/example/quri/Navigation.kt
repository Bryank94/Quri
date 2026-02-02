package com.example.quri

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object Routes {
    const val REGISTER = "register"

    // BottomBar
    const val SUMMARY = "summary"
    const val PROGRESS = "progress"
    const val ADD = "add"
    const val HISTORY = "history"
    const val GOALS = "goals"

    // Secundaria
    const val NEW_GOAL = "new_goal"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.REGISTER
    ) {

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.SUMMARY) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // -------- BottomBar --------
        composable(Routes.SUMMARY) {
            SummaryScreen()
        }

        composable(Routes.PROGRESS) {
            TrackSavingsScreen()
        }

        composable(Routes.ADD) {
            SavingsCategoriesScreen()
        }

        composable(Routes.HISTORY) {
            HistorialScreen()
        }

        composable(Routes.GOALS) {
            MetasScreen()
        }

        // -------- Secundaria --------
        composable(Routes.NEW_GOAL) {
            NewGoalScreen()
        }
    }
}
