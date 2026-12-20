package com.manvith.dopaminediet.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.manvith.dopaminediet.feature.scroll.presentation.ScrollScreen
import com.manvith.dopaminediet.feature.settings.presentation.SettingsScreen
import com.manvith.dopaminediet.ui.appblocking.AppBlockingScreen
import com.manvith.dopaminediet.ui.reelscounter.ReelsCounterScreen
import com.manvith.dopaminediet.ui.screentime.ScreenTimeScreen
import com.manvith.dopaminediet.ui.websiteblocking.WebsiteBlockingScreen

@Composable
fun DopamineDietNavHost() {
    val navController = rememberNavController()

    // Only register screens that currently exist in the repository.
    // Onboarding, dashboard, focus, redirector and statistics are not implemented yet.
    NavHost(navController = navController, startDestination = Screen.Scroll.route) {
        composable(Screen.Scroll.route) { ScrollScreen() }
        composable(Screen.ScreenTime.route) { ScreenTimeScreen() }
        composable(Screen.ReelsCounter.route) { ReelsCounterScreen() }
        composable(Screen.AppBlocking.route) { AppBlockingScreen() }
        composable(Screen.WebsiteBlocking.route) { WebsiteBlockingScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
    }
}
