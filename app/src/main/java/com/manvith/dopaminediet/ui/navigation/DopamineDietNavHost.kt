package com.manvith.dopaminediet.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.manvith.dopaminediet.ui.dashboard.scroll.AnalysisScreen
import com.manvith.dopaminediet.ui.dashboard.scroll.ScrollScreen
import com.manvith.dopaminediet.ui.dashboard.settings.FAQScreen
import com.manvith.dopaminediet.ui.dashboard.settings.FeatureRequestAndIssueScreen
import com.manvith.dopaminediet.ui.dashboard.settings.PermissionsScreen
import com.manvith.dopaminediet.ui.dashboard.settings.PrivacyPolicyScreen
import com.manvith.dopaminediet.ui.dashboard.settings.SettingsScreen
import com.manvith.dopaminediet.ui.dashboard.screentime.applimits.AppLimitsScreen
import com.manvith.dopaminediet.ui.dashboard.screentime.ScreenTimeScreen
import com.manvith.dopaminediet.ui.dashboard.screentime.AllAppsScreen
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
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onOpenScreenTime = { navController.navigateTo(Screen.ScreenTime.route) },
                    onOpenScroll = { navController.navigateTo(Screen.Scroll.route) },
                    onOpenAppBlocking = { navController.navigateTo(Screen.AppBlocking.route) },
                    onOpenWebsiteBlocking = { navController.navigateTo(Screen.WebsiteBlocking.route) },
                    onOpenAppLimits = { navController.navigateTo(Screen.AppLimits.route) }
                )
            }
            composable(Screen.Scroll.route) {
                ScrollScreen(
                    onOpenAnalysis = { navController.navigate(Screen.Analysis.route) },
                    onOpenReelsBlocking = { navController.navigate(Screen.ReelsBlocking.route) },
                    onOpenShortsBlocking = { navController.navigate(Screen.ShortsBlocking.route) }
                )
            }
            composable(Screen.Analysis.route) { AnalysisScreen() }
            composable(Screen.ReelsBlocking.route) {
                BlockingFeaturePlaceholderScreen(title = "Reels Blocking", onBack = { navController.popBackStack() })
            }
            composable(Screen.ShortsBlocking.route) {
                BlockingFeaturePlaceholderScreen(title = "YouTube Shorts Blocking", onBack = { navController.popBackStack() })
            }
            composable(Screen.ScreenTime.route) {
                ScreenTimeScreen(
                    onOpenAppBlocking = { navController.navigate(Screen.AppBlocking.route) },
                    onOpenWebsiteBlocking = { navController.navigate(Screen.WebsiteBlocking.route) },
                    onOpenAppLimits = { navController.navigate(Screen.AppLimits.route) },
                    onOpenAllApps = { navController.navigate(Screen.AllAppsScreenTime.route) }
                )
            }
            composable(Screen.AllAppsScreenTime.route) {
                AllAppsScreen(onBack = { navController.popBackStack() })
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

@Composable
private fun BlockingFeaturePlaceholderScreen(title: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Text("This feature screen is the next implementation step.", color = Color.LightGray)
        TextButton(onClick = onBack) { Text("Back") }
    }
}
