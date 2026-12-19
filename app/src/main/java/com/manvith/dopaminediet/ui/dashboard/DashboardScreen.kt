package com.manvith.dopaminediet.feature.dashboard.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.manvith.dopaminediet.core.navigation.Screen

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Dopamine Diet", style = MaterialTheme.typography.headlineLarge)
        listOf(
            "Scroll" to Screen.Scroll.route,
            "Screen time" to Screen.ScreenTime.route,
            "App blocking" to Screen.AppBlocking.route,
            "Website blocking" to Screen.WebsiteBlocking.route,
            "Redirector" to Screen.Redirector.route,
            "Focus" to Screen.Focus.route,
            "Statistics" to Screen.Statistics.route,
            "Settings" to Screen.Settings.route
        ).forEach { (label, route) ->
            Button(onClick = { onNavigate(route) }, modifier = Modifier.fillMaxWidth()) {
                Text(label)
            }
        }
    }
}
