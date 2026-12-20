package com.manvith.dopaminediet.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.manvith.dopaminediet.feature.scroll.presentation.ScrollScreen
import com.manvith.dopaminediet.feature.settings.presentation.SettingsScreen
import com.manvith.dopaminediet.ui.dashboard.DashboardBottomNavigation
import com.manvith.dopaminediet.ui.dashboard.screentime.ScreenTimeScreen

@Composable
fun DopamineDietNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            DashboardBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Scroll.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Scroll.route) { ScrollScreen() }
            composable(Screen.ScreenTime.route) { ScreenTimeScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
