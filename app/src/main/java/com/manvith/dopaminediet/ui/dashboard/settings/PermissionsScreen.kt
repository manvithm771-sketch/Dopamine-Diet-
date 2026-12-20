package com.manvith.dopaminediet.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class PermissionInfo(val title: String, val purpose: String, val accessType: String)

private val permissionItems = listOf(
    PermissionInfo("Usage Access", "Reads Android usage statistics to calculate screen-time information and show app usage.", "Special app access"),
    PermissionInfo("App Blocking Accessibility", "Supports detection of selected app usage so the app-blocking experience can work.", "Accessibility service"),
    PermissionInfo("Reels Counter Accessibility", "Supports approximate detection of scrolling activity in supported short-video apps.", "Accessibility service"),
    PermissionInfo("Notifications", "Allows the app to show notifications related to enabled features and reminders.", "Android permission"),
    PermissionInfo("Website Blocking VPN", "Creates a local VPN connection when you enable website blocking. Android displays a system consent prompt.", "VPN consent")
)

private val PermissionBackground = Color(0xFF080808)
private val PermissionCard = Color(0xFF1D1D1F)
private val PermissionText = Color(0xFFF5F5F5)
private val PermissionMuted = Color(0xFFA5A5A5)

@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(PermissionBackground),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            TextButton(onClick = onBack) { Text("‹  Back", color = PermissionText) }
            Text("Permissions", color = PermissionText, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "Understand why each Android access is used. You remain in control of granting or revoking it.",
                color = PermissionMuted,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 5.dp, bottom = 8.dp)
            )
        }
        items(permissionItems.size) { index ->
            PermissionCard(permissionItems[index])
        }
        item {
            Surface(color = Color(0xFF29231D), shape = RoundedCornerShape(15.dp)) {
                Text(
                    "Important: Dopamine Diet cannot silently grant special access. Android asks you to approve Usage Access, Accessibility access and VPN consent through its system interface. You can review or revoke access in Android Settings.",
                    modifier = Modifier.padding(16.dp),
                    color = Color(0xFFE8D9C5),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(item: PermissionInfo) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PermissionCard,
        shape = RoundedCornerShape(17.dp)
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title,
                    modifier = Modifier.weight(1f),
                    color = PermissionText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(item.purpose, color = PermissionMuted, style = MaterialTheme.typography.bodyMedium)
            Text(
                item.accessType.uppercase(),
                color = Color(0xFFC9B18E),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
