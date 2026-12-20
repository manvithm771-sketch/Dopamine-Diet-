package com.manvith.dopaminediet.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SettingsBackground = Color(0xFF080808)
private val SettingsPanel = Color(0xFF1D1D1F)
private val SettingsDividerColor = Color(0xFF383838)
private val SettingsPrimaryText = Color(0xFFF5F5F5)
private val SettingsSecondaryText = Color(0xFFA5A5A5)
private val SettingsIconColor = Color(0xFFD7D7D7)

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
            description = "Theme and appearance controls will be added here when the available options are defined.",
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
        modifier = Modifier
            .fillMaxSize()
            .background(SettingsBackground),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Settings",
                color = SettingsPrimaryText,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )
        }

        item {
            ProfileHeader(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SettingsPanel, RoundedCornerShape(22.dp))
                    .padding(horizontal = 16.dp, vertical = 5.dp)
            ) {
                // Voice is shown in the approved visual layout. Its destination/behavior
                // is intentionally not invented before a Voice feature is specified.
                SettingsDisplayRow(
                    title = "Voice",
                    symbol = "♫"
                )
                SettingsMenuDivider()
                SettingsMenuRow("FAQ", "?", onOpenFaq)
                SettingsMenuDivider()
                SettingsMenuRow("Permissions", "♧", onOpenPermissions)
                SettingsMenuDivider()
                SettingsMenuRow(
                    "Feature Request & Issues",
                    "✉",
                    onOpenFeatureRequestAndIssue
                )
                SettingsMenuDivider()
                SettingsMenuRow("Privacy Policy", "▣", onOpenPrivacyPolicy)
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            // These existing internal subpages remain available without adding
            // extra rows to the screenshot-matched main menu.
            TextButton(onClick = onOpenAppearance) {
                Text("Appearance", color = SettingsSecondaryText)
            }
            TextButton(onClick = onOpenAbout) {
                Text("About Dopamine Diet", color = SettingsSecondaryText)
            }
        }
    }
}

@Composable
private fun ProfileHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .background(Color(0xFF55575A), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "●",
                color = Color(0xFFE5E5E5),
                fontSize = 54.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = "Your Profile",
                color = SettingsPrimaryText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "✎",
                color = SettingsPrimaryText,
                fontSize = 19.sp
            )
        }

        Text(
            text = "Account details",
            color = SettingsSecondaryText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SettingsDisplayRow(
    title: String,
    symbol: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsRowIcon(symbol)
        Text(
            text = title,
            color = SettingsPrimaryText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SettingsMenuRow(
    title: String,
    symbol: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsRowIcon(symbol)
        Text(
            text = title,
            color = SettingsPrimaryText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SettingsRowIcon(symbol: String) {
    Box(
        modifier = Modifier.size(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = SettingsIconColor,
            fontSize = 23.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun SettingsMenuDivider() {
    HorizontalDivider(
        color = SettingsDividerColor,
        thickness = 0.7.dp
    )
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
            .background(SettingsBackground)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("‹  Back", color = SettingsPrimaryText)
        }
        Text(
            text = title,
            color = SettingsPrimaryText,
            style = MaterialTheme.typography.headlineMedium
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SettingsPanel,
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = heading,
                    color = SettingsPrimaryText,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = description,
                    color = SettingsSecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
