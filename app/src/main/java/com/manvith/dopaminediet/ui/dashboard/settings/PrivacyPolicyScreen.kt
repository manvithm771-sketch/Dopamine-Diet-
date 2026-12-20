package com.manvith.dopaminediet.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class PrivacySection(val title: String, val body: String)

private val privacySections = listOf(
    PrivacySection("Information and device access", "Dopamine Diet includes features that may request Android Usage Access, Accessibility access, notification permission and VPN consent. These accesses support the features described on the Permissions screen. You choose whether to grant special access through Android."),
    PrivacySection("Screen-time and activity information", "Screen-time and supported activity indicators are derived from Android device usage information and feature events. Some figures may be approximate or delayed because of Android platform behavior and differences between supported apps."),
    PrivacySection("App blocking and website blocking", "If you enable these features, the app uses the relevant Android capabilities to provide the blocking experience. Website blocking may establish a VPN connection on the device after you approve Android's consent prompt."),
    PrivacySection("Your choices", "You can disable optional features and review or revoke special app access through Android Settings. Revoking access may prevent the related feature from working."),
    PrivacySection("Data storage and sharing", "The app's final storage, retention, diagnostics and data-sharing practices must be documented against the completed implementation before release. This screen is not a substitute for that verified policy."),
    PrivacySection("Contact and policy updates", "A verified contact address and policy update date will be added when the app's official privacy contact and release policy are established.")
)

private val PrivacyBackground = Color(0xFF080808)
private val PrivacyCard = Color(0xFF1D1D1F)
private val PrivacyText = Color(0xFFF5F5F5)
private val PrivacyMuted = Color(0xFFA5A5A5)

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(PrivacyBackground),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            TextButton(onClick = onBack) { Text("‹  Back", color = PrivacyText) }
            Text(
                "Privacy Policy",
                color = PrivacyText,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "How Dopamine Diet's Android features relate to device access and information.",
                color = PrivacyMuted,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 5.dp, bottom = 8.dp)
            )
        }
        items(privacySections.size) { index ->
            val section = privacySections[index]
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PrivacyCard,
                shape = RoundedCornerShape(17.dp)
            ) {
                Column(
                    modifier = Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        section.title,
                        color = PrivacyText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        section.body,
                        color = PrivacyMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        item {
            Surface(color = Color(0xFF29231D), shape = RoundedCornerShape(14.dp)) {
                Text(
                    "Release note: verify and replace the storage, retention, sharing and contact sections with the app's actual implemented practices before publishing this policy.",
                    modifier = Modifier.padding(15.dp),
                    color = Color(0xFFE8D9C5),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
