package com.manvith.screentime.feature.dashboard
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.manvith.screentime.core.navigation.Screen
@Composable
fun DashboardScreen(onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Screen-Time", style = MaterialTheme.typography.headlineLarge)
        listOf("Screen time" to Screen.ScreenTime.route, "App blocking" to Screen.AppBlocking.route,
            "Website blocking" to Screen.WebsiteBlocking.route, "Redirector" to Screen.Redirector.route,
            "Focus" to Screen.Focus.route, "Statistics" to Screen.Statistics.route, "Settings" to Screen.Settings.route)
            .forEach { (label, route) -> Button(onClick = { onNavigate(route) }) { Text(label) } }
    }
}
