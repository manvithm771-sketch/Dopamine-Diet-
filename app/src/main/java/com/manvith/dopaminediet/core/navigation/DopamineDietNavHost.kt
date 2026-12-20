package com.manvith.dopaminediet.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.manvith.dopaminediet.ui.appblocking.AppBlockingScreen
import com.manvith.dopaminediet.feature.dashboard.presentation.DashboardScreen
import com.manvith.dopaminediet.feature.focus.presentation.FocusScreen
import com.manvith.dopaminediet.feature.onboarding.OnboardingScreen
import com.manvith.dopaminediet.feature.redirector.presentation.RedirectorScreen
import com.manvith.dopaminediet.feature.scroll.presentation.ScrollScreen
import com.manvith.dopaminediet.feature.settings.presentation.SettingsScreen
import com.manvith.dopaminediet.ui.screentime.ScreenTimeScreen
import com.manvith.dopaminediet.ui.reelscounter.ReelsCounterScreen
import com.manvith.dopaminediet.feature.statistics.presentation.StatisticsScreen
import com.manvith.dopaminediet.ui.websiteblocking.WebsiteBlockingScreen

@Composable
fun DopamineDietNavHost() {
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
        composable(Screen.ReelsCounter.route) { ReelsCounterScreen() }
        composable(Screen.AppBlocking.route) { AppBlockingScreen() }
        composable(Screen.WebsiteBlocking.route) { WebsiteBlockingScreen() }
        composable(Screen.Redirector.route) { RedirectorScreen() }
        composable(Screen.Focus.route) { FocusScreen() }
        composable(Screen.Statistics.route) { StatisticsScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
    }
}
