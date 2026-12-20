package com.manvith.dopaminediet.ui.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight

/**
 * Bottom navigation for the currently implemented dashboard destinations.
 * Navigation itself is owned by DopamineDietNavHost.
 */
@Composable
fun DashboardBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavigationDestination(
            route = Screen.Scroll.route,
            label = "Scroll",
            symbol = "⌂"
        ),
        BottomNavigationDestination(
            route = Screen.ScreenTime.route,
            label = "Screen Time",
            symbol = "◷"
        ),
        BottomNavigationDestination(
            route = Screen.Settings.route,
            label = "Settings",
            symbol = "⚙"
        )
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        items.forEach { destination ->
            val selected = currentRoute == destination.route ||
                (destination.route == Screen.ScreenTime.route &&
                    currentRoute in setOf(Screen.AppBlocking.route, Screen.WebsiteBlocking.route))
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onNavigate(destination.route) },
                icon = {
                    Text(
                        text = destination.symbol,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

private data class BottomNavigationDestination(
    val route: String,
    val label: String,
    val symbol: String
)
