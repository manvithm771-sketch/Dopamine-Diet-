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
import com.manvith.dopaminediet.feature.scroll.presentation.AnalysisScreen
import com.manvith.dopaminediet.feature.scroll.presentation.ScrollScreen
import com.manvith.dopaminediet.feature.settings.presentation.FAQScreen
import com.manvith.dopaminediet.feature.settings.presentation.FeatureRequestAndIssueScreen
import com.manvith.dopaminediet.feature.settings.presentation.PermissionsScreen
import com.manvith.dopaminediet.feature.settings.presentation.PrivacyPolicyScreen
import com.manvith.dopaminediet.feature.settings.presentation.SettingsScreen
import com.manvith.dopaminediet.feature.applimits.AppLimitsScreen
import com.manvith.dopaminediet.ui.dashboard.screentime.ScreenTimeScreen
import com.manvith.dopaminediet.ui.dashboard.screentime.AppBlockingScreen
import com.manvith.dopaminediet.ui.dashboard.screentime.WebsiteBlockingScreen

@Composable
fun DopamineDietNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            DashboardBottomNavigation(currentRoute = currentRoute, onNavigate = navController::navigateTo)
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Screen.Scroll.route, modifier = Modifier.padding(innerPadding)) {
            composable(Screen.Scroll.route) {
                ScrollScreen(onOpenAnalysis = { navController.navigate(Screen.Analysis.route) })
            }
            composable(Screen.Analysis.route) { AnalysisScreen() }
            composable(Screen.ScreenTime.route) {
                ScreenTimeScreen(
                    onOpenAppBlocking = { navController.navigate(Screen.AppBlocking.route) },
                    onOpenWebsiteBlocking = { navController.navigate(Screen.WebsiteBlocking.route) },
                    onOpenAppLimits = { navController.navigate(Screen.AppLimits.route) }
                )
            }
            composable(Screen.AppBlocking.route) { AppBlockingScreen() }
            composable(Screen.AppLimits.route) { AppLimitsScreen() }
            composable(Screen.WebsiteBlocking.route) { WebsiteBlockingScreen() }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onOpenPermissions = { navController.navigate(Screen.SettingsPermissions.route) },
                    onOpenFaq = { navController.navigate(Screen.SettingsFaq.route) },
                    onOpenFeatureRequestAndIssue = { navController.navigate(Screen.SettingsFeatureRequestAndIssue.route) },
                    onOpenPrivacyPolicy = { navController.navigate(Screen.SettingsPrivacyPolicy.route) }
                )
            }
            composable(Screen.SettingsPermissions.route) { PermissionsScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.SettingsFaq.route) { FAQScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.SettingsFeatureRequestAndIssue.route) { FeatureRequestAndIssueScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.SettingsPrivacyPolicy.route) { PrivacyPolicyScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
