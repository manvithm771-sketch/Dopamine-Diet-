package com.manvith.dopaminediet.ui.navigation

/**
 * Central route definitions used by the dashboard bottom navigation and NavHost.
 */
object Screen {
    data class Destination(val route: String)

    val Home = Destination("home")
    val Scroll = Destination("scroll")
    val Analysis = Destination("analysis")
    val ReelsBlocking = Destination("reels_blocking")
    val ShortsBlocking = Destination("shorts_blocking")
    val ScreenTime = Destination("screen_time")
    val AllAppsScreenTime = Destination("screen_time_all_apps")
    val AppBlocking = Destination("app_blocking")
    val AppLimits = Destination("app_limits")
    val WebsiteBlocking = Destination("website_blocking")
    val Settings = Destination("settings")
    val SettingsPermissions = Destination("settings_permissions")
    val SettingsFaq = Destination("settings_faq")
    val SettingsFeatureRequestAndIssue = Destination("settings_feature_request_and_issue")
    val SettingsPrivacyPolicy = Destination("settings_privacy_policy")
}
