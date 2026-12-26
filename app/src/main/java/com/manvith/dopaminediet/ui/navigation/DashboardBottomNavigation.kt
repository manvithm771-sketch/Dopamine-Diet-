package com.manvith.dopaminediet.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GlassNavigationBackground = Color(0xD91B1D20)
private val GlassNavigationBorder = Color(0xFF3B3E42)
private val NavigationActive = Color(0xFFF4F5F6)
private val NavigationInactive = Color(0xFFB8BBC0)
private val NavigationSelectedBackground = Color(0xFF414449)

/**
 * Floating glass navigation: three labeled destinations and a separate
 * circular Settings control. Navigation is owned by DopamineDietNavHost.
 */
@Composable
fun DashboardBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavigationDestination(Screen.Home.route, "Home", "⌂"),
        BottomNavigationDestination(Screen.ScreenTime.route, "Screen Time", "◷"),
        BottomNavigationDestination(Screen.Scroll.route, "Scroll", "▤")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(72.dp)
                .clip(CircleShape)
                .background(GlassNavigationBackground)
                .border(BorderStroke(1.dp, GlassNavigationBorder), CircleShape)
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items.forEach { destination ->
                val selected = currentRoute == destination.route ||
                    (destination.route == Screen.ScreenTime.route &&
                        currentRoute in setOf(
                            Screen.AllAppsScreenTime.route,
                            Screen.AppBlocking.route,
                            Screen.AppLimits.route,
                            Screen.WebsiteBlocking.route
                        ))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clip(CircleShape)
                        .background(if (selected) NavigationSelectedBackground else Color.Transparent)
                        .clickable { if (!selected) onNavigate(destination.route) }
                        .padding(horizontal = 3.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = destination.symbol,
                        color = if (selected) NavigationActive else NavigationInactive,
                        fontSize = 23.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                    Text(
                        text = destination.label,
                        color = if (selected) NavigationActive else NavigationInactive,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        val settingsSelected = currentRoute == Screen.Settings.route ||
            currentRoute in setOf(
                Screen.SettingsPermissions.route,
                Screen.SettingsFaq.route,
                Screen.SettingsFeatureRequestAndIssue.route,
                Screen.SettingsPrivacyPolicy.route
            )
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(GlassNavigationBackground)
                .border(
                    BorderStroke(1.dp, GlassNavigationBorder),
                    CircleShape
                )
                .clickable { if (!settingsSelected) onNavigate(Screen.Settings.route) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "⚙",
                color = if (settingsSelected) NavigationActive else NavigationInactive,
                fontSize = 27.sp,
                fontWeight = if (settingsSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

private data class BottomNavigationDestination(
    val route: String,
    val label: String,
    val symbol: String
)
