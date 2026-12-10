package com.nattwoo.alertavecinal.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nattwoo.alertavecinal.presentation.detail.DetailScreen
import com.nattwoo.alertavecinal.presentation.editreport.EditReportScreen
import com.nattwoo.alertavecinal.presentation.login.LoginScreen
import com.nattwoo.alertavecinal.presentation.map.MapScreen
import com.nattwoo.alertavecinal.presentation.newreport.NewReportScreen
import com.nattwoo.alertavecinal.presentation.settings.SettingsScreen

@Composable
fun AppNavHost(
    isLoggedIn: Boolean,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = if (isLoggedIn) Routes.MAP else Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Routes.MAP) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
            )
        }
        composable(Routes.MAP) {
            MapScreen(
                onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                onNewReport = { navController.navigate(Routes.NEW_REPORT) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.NEW_REPORT) {
            NewReportScreen(
                onBack = { navController.popBackStack() },
                onSubmitted = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_INCIDENT_ID) { type = NavType.StringType }),
        ) {
            DetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.edit(id)) },
            )
        }
        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument(Routes.ARG_INCIDENT_ID) { type = NavType.StringType }),
        ) {
            EditReportScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onSignedOut = {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                },
            )
        }
    }
}
