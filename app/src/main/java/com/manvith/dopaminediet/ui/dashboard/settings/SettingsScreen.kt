package com.manvith.dopaminediet.feature.settings.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private enum class SettingsPage { MAIN, APPEARANCE, ABOUT }

@Composable
fun SettingsScreen(
    onOpenPermissions: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenFeatureRequestAndIssue: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit
) {
    var currentPage by rememberSaveable { mutableStateOf(SettingsPage.MAIN) }

    when (currentPage) {
        SettingsPage.MAIN -> SettingsMainContent(
            onOpenPermissions = onOpenPermissions,
            onOpenFaq = onOpenFaq,
            onOpenFeatureRequestAndIssue = onOpenFeatureRequestAndIssue,
            onOpenPrivacyPolicy = onOpenPrivacyPolicy,
            onOpenAppearance = { currentPage = SettingsPage.APPEARANCE },
            onOpenAbout = { currentPage = SettingsPage.ABOUT }
        )
        SettingsPage.APPEARANCE -> SettingsSubpage(
            title = "Appearance",
            heading = "Appearance preferences",
            description = "Theme and appearance controls will be added here when the visual options are defined.",
            onBack = { currentPage = SettingsPage.MAIN }
        )
        SettingsPage.ABOUT -> SettingsSubpage(
            title = "About Dopamine Diet",
            heading = "Application information",
            description = "Dopamine Diet helps you understand and manage your digital habits. Version information will be connected to the app build configuration.",
            onBack = { currentPage = SettingsPage.MAIN }
        )
    }
}

@Composable
private fun SettingsMainContent(
    onOpenPermissions: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenFeatureRequestAndIssue: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenAbout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Settings", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Make Dopamine Diet work the way you want.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            SettingsSection("SETTINGS") {
                SettingsRow("FAQ", "Frequently asked questions", "?", onOpenFaq)
                SettingsDivider()
                SettingsRow(
                    "Permissions",
                    "Review the access required by app features",
                    "P",
                    onOpenPermissions
                )
                SettingsDivider()
                SettingsRow(
                    "Feature Request & Issues",
                    "Share ideas or report a problem",
                    "+",
                    onOpenFeatureRequestAndIssue
                )
                SettingsDivider()
                SettingsRow(
                    "Privacy Policy",
                    "Learn how app data is handled",
                    "L",
                    onOpenPrivacyPolicy
                )
                SettingsDivider()
                SettingsRow("Appearance", "Customize the app's look", "A", onOpenAppearance)
                SettingsDivider()
                SettingsRow(
                    "About Dopamine Diet",
                    "App information and version details",
                    "i",
                    onOpenAbout
                )
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SettingsSubpage(
    title: String,
    heading: String,
    description: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹  Back") }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(heading, style = MaterialTheme.typography.titleMedium)
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    description: String,
    symbol: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        ) {
            Text(
                symbol,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text("›", style = MaterialTheme.typography.headlineSmall, color = Color.Gray)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    )
}
