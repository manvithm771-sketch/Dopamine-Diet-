package com.manvith.dopaminediet.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.border

private val GlassNavigationBackground = Color(0xFF171B20)
private val GlassNavigationBorder = Color(0xFF343A40)
private val NavigationActive = Color(0xFF4ADCF5)
private val NavigationInactive = Color(0xFFA0A5AD)

/**
 * Four-destination premium glass dashboard navigation.
 * Navigation itself is owned by DopamineDietNavHost.
 */
@Composable
fun DashboardBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavigationDestination(Screen.Home.route, "Home", "⌂"),
        BottomNavigationDestination(Screen.Scroll.route, "Scroll", "▣"),
        BottomNavigationDestination(Screen.ScreenTime.route, "Screen Time", "◷"),
        BottomNavigationDestination(Screen.Settings.route, "Settings", "⚙")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .height(76.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(GlassNavigationBackground)
            .border(BorderStroke(1.dp, GlassNavigationBorder), RoundedCornerShape(24.dp))
            .padding(horizontal = 5.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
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
            val tint = if (selected) NavigationActive else NavigationInactive

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { if (!selected) onNavigate(destination.route) }
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = destination.symbol,
                    color = tint,
                    fontSize = 23.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(
                    text = destination.label,
                    color = tint,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

private data class BottomNavigationDestination(
    val route: String,
    val label: String,
    val symbol: String
)
