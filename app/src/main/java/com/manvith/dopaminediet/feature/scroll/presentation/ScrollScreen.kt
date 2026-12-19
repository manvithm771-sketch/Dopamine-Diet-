package com.manvith.dopaminediet.feature.scroll.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ScrollScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Scroll", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Build healthier scrolling habits and take control of your time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily scrolling goal", style = MaterialTheme.typography.titleMedium)
                    Text("Not set", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Choose a daily limit to make your scrolling more intentional.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        item {
            ScrollInfoCard(
                title = "Your scrolling apps",
                description = "Choose which social and content apps should be included in your scrolling plan."
            )
        }
        item {
            ScrollInfoCard(
                title = "Mindful reminders",
                description = "Get a gentle reminder when it is time to pause and check whether you want to keep scrolling."
            )
        }
        item {
            Text(
                "Controls and app-level tracking will be connected in a later implementation step.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScrollInfoCard(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
