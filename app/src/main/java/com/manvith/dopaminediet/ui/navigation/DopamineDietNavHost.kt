package com.manvith.dopaminediet.ui.navigation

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
import com.manvith.dopaminediet.feature.settings.presentation.AboutSettingsScreen
import com.manvith.dopaminediet.feature.settings.presentation.AppearanceSettingsScreen
import com.manvith.dopaminediet.feature.settings.presentation.NotificationsSettingsScreen
import com.manvith.dopaminediet.feature.settings.presentation.PermissionsSettingsScreen
import com.manvith.dopaminediet.feature.settings.presentation.SettingsScreen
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
                onNavigate = navController::navigateTo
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
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onOpenPermissions = { navController.navigate(Screen.SettingsPermissions.route) },
                    onOpenNotifications = { navController.navigate(Screen.SettingsNotifications.route) },
                    onOpenAppearance = { navController.navigate(Screen.SettingsAppearance.route) },
                    onOpenAbout = { navController.navigate(Screen.SettingsAbout.route) }
                )
            }
            composable(Screen.SettingsPermissions.route) {
                PermissionsSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.SettingsNotifications.route) {
                NotificationsSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.SettingsAppearance.route) {
                AppearanceSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.SettingsAbout.route) {
                AboutSettingsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
