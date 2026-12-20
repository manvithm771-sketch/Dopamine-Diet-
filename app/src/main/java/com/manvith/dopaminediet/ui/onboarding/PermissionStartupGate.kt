package com.manvith.dopaminediet.ui.onboarding

import android.Manifest
import android.content.Intent
import android.net.VpnService
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.manvith.dopaminediet.platform.permission.PermissionManager
import com.manvith.dopaminediet.platform.permission.PermissionStatus
import com.manvith.dopaminediet.platform.permission.PermissionType

private data class PermissionItem(
    val type: PermissionType,
    val title: String,
    val explanation: String
)

private val requiredPermissions = listOf(
    PermissionItem(PermissionType.USAGE_ACCESS, "Usage access", "Required to measure screen time and app usage."),
    PermissionItem(PermissionType.ACCESSIBILITY_APP_BLOCKING, "App-blocking accessibility", "Allows Dopamine Diet to detect when a blocked app is opened."),
    PermissionItem(PermissionType.ACCESSIBILITY_REELS_COUNTER, "Reels counter accessibility", "Allows the app to observe supported feed scrolling events for its estimated counter."),
    PermissionItem(PermissionType.NOTIFICATIONS, "Notifications", "Allows reminders and protection status notifications."),
    PermissionItem(PermissionType.VPN_SERVICE, "Website-blocking VPN", "Allows local DNS filtering for the websites you choose to block.")
)

@Composable
fun PermissionStartupGate(
    permissionManager: PermissionManager,
    content: @Composable () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshKey by remember { mutableIntStateOf(0) }
    val allGranted = remember(refreshKey) {
        requiredPermissions.all {
            permissionManager.check(it.type) == PermissionStatus.GRANTED
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (allGranted) content()
    else PermissionSetupScreen(permissionManager, refreshKey) { refreshKey++ }
}

@Composable
private fun PermissionSetupScreen(
    permissionManager: PermissionManager,
    refreshKey: Int,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefresh() }
    val vpnLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { onRefresh() }

    // Re-evaluate status after returning from Android Settings.
    val statuses = remember(refreshKey) {
        requiredPermissions.associate { it.type to permissionManager.check(it.type) }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Set up Dopamine Diet", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Enable the access below so the app's screen-time, app-blocking, reels-counter and website-blocking features can work. Android will ask you to approve each protected setting.",
                style = MaterialTheme.typography.bodyMedium
            )

            requiredPermissions.forEach { item ->
                val status = statuses[item.type] ?: PermissionStatus.UNAVAILABLE
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.explanation, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (status == PermissionStatus.GRANTED) "Enabled" else "Not enabled",
                            color = if (status == PermissionStatus.GRANTED)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                        if (status != PermissionStatus.GRANTED) {
                            Button(
                                onClick = {
                                    when (item.type) {
                                        PermissionType.NOTIFICATIONS -> {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else onRefresh()
                                        }
                                        PermissionType.VPN_SERVICE -> {
                                            val intent = VpnService.prepare(context)
                                            if (intent != null) vpnLauncher.launch(intent) else onRefresh()
                                        }
                                        else -> permissionManager.openSettings(item.type)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    when (item.type) {
                                        PermissionType.USAGE_ACCESS -> "Open usage access settings"
                                        PermissionType.ACCESSIBILITY_APP_BLOCKING,
                                        PermissionType.ACCESSIBILITY_REELS_COUNTER -> "Open accessibility settings"
                                        PermissionType.NOTIFICATIONS -> "Allow notifications"
                                        PermissionType.VPN_SERVICE -> "Allow website-blocking VPN"
                                        else -> "Open settings"
                                    }
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("Check permissions again")
            }
            Text(
                "Foreground-service support and installed-app visibility are declared by the app and do not need a separate user permission prompt.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
