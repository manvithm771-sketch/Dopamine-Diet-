package com.manvith.dopaminediet.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.manvith.dopaminediet.feature.scroll.presentation.ScrollScreen
import com.manvith.dopaminediet.feature.settings.presentation.SettingsScreen
import com.manvith.dopaminediet.ui.dashboard.screentime.ScreenTimeScreen

@Composable
fun DopamineDietNavHost() {
    val navController = rememberNavController()

    // Only the dashboard-area screens remain registered during the UI rebuild.
    NavHost(
        navController = navController,
        startDestination = Screen.Scroll.route
    ) {
        composable(Screen.Scroll.route) { ScrollScreen() }
        composable(Screen.ScreenTime.route) { ScreenTimeScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
    }
}
