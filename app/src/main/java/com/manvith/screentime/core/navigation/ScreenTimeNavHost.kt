package com.manvith.screentime.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.manvith.screentime.feature.appblocking.presentation.AppBlockingScreen
import com.manvith.screentime.feature.dashboard.presentation.DashboardScreen
import com.manvith.screentime.feature.focus.presentation.FocusScreen
import com.manvith.screentime.feature.onboarding.OnboardingScreen
import com.manvith.screentime.feature.redirector.presentation.RedirectorScreen
import com.manvith.screentime.feature.scroll.presentation.ScrollScreen
import com.manvith.screentime.feature.settings.presentation.SettingsScreen
import com.manvith.screentime.feature.screentime.presentation.ScreenTimeScreen
import com.manvith.screentime.feature.statistics.presentation.StatisticsScreen
import com.manvith.screentime.feature.websiteblocking.presentation.WebsiteBlockingScreen

@Composable
fun ScreenTimeNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = Screen.Onboarding.route) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen {
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            }
        }
        composable(Screen.Dashboard.route) { DashboardScreen { navController.navigate(it) } }
        composable(Screen.Scroll.route) { ScrollScreen() }
        composable(Screen.ScreenTime.route) { ScreenTimeScreen() }
        composable(Screen.AppBlocking.route) { AppBlockingScreen() }
        composable(Screen.WebsiteBlocking.route) { WebsiteBlockingScreen() }
        composable(Screen.Redirector.route) { RedirectorScreen() }
        composable(Screen.Focus.route) { FocusScreen() }
        composable(Screen.Statistics.route) { StatisticsScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
    }
}