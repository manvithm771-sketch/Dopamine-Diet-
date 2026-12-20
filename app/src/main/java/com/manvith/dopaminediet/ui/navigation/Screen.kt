package com.manvith.dopaminediet.ui.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Dashboard : Screen("dashboard")
    data object Scroll : Screen("scroll")
    data object Analysis : Screen("analysis")
    data object ReelsBlocking : Screen("reels_blocking")
    data object ShortsBlocking : Screen("shorts_blocking")
    data object ScreenTime : Screen("screen_time")
    data object ReelsCounter : Screen("reels_counter")
    data object AppBlocking : Screen("app_blocking")
    data object AppLimits : Screen("app_limits")
    data object WebsiteBlocking : Screen("website_blocking")
    data object Redirector : Screen("redirector")
    data object Focus : Screen("focus")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")
    data object SettingsPermissions : Screen("settings_permissions")
    data object SettingsFaq : Screen("settings_faq")
    data object SettingsFeatureRequestAndIssue : Screen("settings_feature_request_and_issue")
    data object SettingsPrivacyPolicy : Screen("settings_privacy_policy")
}
