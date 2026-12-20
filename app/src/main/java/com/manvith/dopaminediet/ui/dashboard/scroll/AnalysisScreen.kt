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

/**
 * Standalone UI for the scroll-usage analysis destination.
 *
 * Usage data and analytics state are intentionally not connected yet.
 */
@Composable
fun AnalysisScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Scroll analysis", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Understand your scrolling patterns and review your progress.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Total scroll time", style = MaterialTheme.typography.titleMedium)
                    Text("—", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Usage insights will appear here when analytics data is connected.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            AnalysisInfoCard(
                title = "Daily activity",
                description = "A daily breakdown of your scrolling activity will be shown here."
            )
        }

        item {
            AnalysisInfoCard(
                title = "Most-used scrolling apps",
                description = "Your highest-usage apps will be listed here after tracking is connected."
            )
        }

        item {
            AnalysisInfoCard(
                title = "Weekly trend",
                description = "Review changes in your scrolling time across the week."
            )
        }
    }
}

@Composable
private fun AnalysisInfoCard(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
