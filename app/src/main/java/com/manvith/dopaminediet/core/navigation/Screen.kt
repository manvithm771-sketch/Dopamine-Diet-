package com.manvith.dopaminediet.core.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Dashboard : Screen("dashboard")
    data object Scroll : Screen("scroll")
    data object ScreenTime : Screen("screen_time")
    data object ReelsCounter : Screen("reels_counter")
    data object AppBlocking : Screen("app_blocking")
    data object WebsiteBlocking : Screen("website_blocking")
    data object Redirector : Screen("redirector")
    data object Focus : Screen("focus")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")
}
