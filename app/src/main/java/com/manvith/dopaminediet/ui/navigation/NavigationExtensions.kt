package com.manvith.dopaminediet.ui.navigation

import androidx.navigation.NavHostController

/**
 * Navigates to a route without adding duplicate copies of the same destination
 * when it is already at the top of the back stack.
 */
fun NavHostController.navigateTo(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}
