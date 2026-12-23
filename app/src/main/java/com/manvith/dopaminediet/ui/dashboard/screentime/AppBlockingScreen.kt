package com.manvith.dopaminediet.ui.dashboard.screentime

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp
import com.manvith.dopaminediet.feature.appblocking.AppBlockingViewModel
import com.manvith.dopaminediet.platform.appblocking.AppBlockingAccessibilityService
import com.manvith.dopaminediet.platform.appblocking.AppBlockingDiagnostics

@Composable
fun AppBlockingScreen(
    viewModel: AppBlockingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val diagnosticEntries by AppBlockingDiagnostics.entries.collectAsStateWithLifecycle()
    var showDiagnostics by rememberSaveable { mutableStateOf(false) }
    var showKeepActiveSetup by rememberSaveable { mutableStateOf(true) }
    var showDurationMenu by rememberSaveable { mutableStateOf(false) }
    var selectedDuration by rememberSaveable { mutableStateOf("Permanent") }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun refreshServiceStatus() {
        val manager = context.getSystemService(AccessibilityManager::class.java)
        val expectedService = ComponentName(context, AppBlockingAccessibilityService::class.java)
        val enabled = manager
            ?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            ?.any { info ->
                val serviceInfo = info.resolveInfo?.serviceInfo
                serviceInfo?.packageName == expectedService.packageName &&
                    serviceInfo.name == expectedService.className
            } == true
        viewModel.updateAccessibilityServiceEnabled(enabled)
    }

    DisposableEffect(lifecycleOwner, context) {
        refreshServiceStatus()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshServiceStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val visibleApps = state.installedApps.filter {
        it.appName.contains(state.searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column {
                Text(
                    "App Blocking",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Choose the apps you want Dopamine Diet to block.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (state.isAccessibilityServiceEnabled)
                    MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.errorContainer
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        if (state.isAccessibilityServiceEnabled) "Blocking service is enabled"
                        else "Blocking service is not enabled",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (state.isAccessibilityServiceEnabled)
                            "Selected apps will be intercepted while this service is active."
                        else
                            "Enable Dopamine Diet App Blocking in Android Accessibility settings. Android requires you to switch it on manually.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            }
                        }
                    ) {
                        Text(
                            if (state.isAccessibilityServiceEnabled)
                                "Review accessibility settings"
                            else "Enable accessibility service"
                        )
                    }
                }
            }
        }

        if (!state.keepBlockingSetupCompleted && showKeepActiveSetup) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Keep blocking active", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Battery: set Dopamine Diet to No restrictions in Battery optimization.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                        )
                                    }
                                }
                            ) { Text("Battery settings") }
                            TextButton(
                                onClick = { openManufacturerAutostartSettings(context) }
                            ) { Text("Autostart settings") }
                        }
                        Text(
                            "Autostart is especially relevant on Xiaomi, Oppo, Vivo and Realme. On Samsung, review background battery usage in App info. Lock Dopamine Diet in Recent apps if your phone supports it.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showKeepActiveSetup = false }) {
                                Text("Skip for now")
                            }
                            TextButton(onClick = viewModel::completeKeepBlockingSetup) {
                                Text("I've completed this")
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search installed apps") }
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Block duration", style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showDurationMenu = true }) {
                        Text(selectedDuration)
                    }
                    DropdownMenu(
                        expanded = showDurationMenu,
                        onDismissRequest = { showDurationMenu = false }
                    ) {
                        listOf("Permanent", "15 minutes", "1 hour", "24 hours").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedDuration = option
                                    showDurationMenu = false
                                }
                            )
                        }
                    }
                }
                Text(
                    "This duration applies when you turn an app's block switch on. Turning it off removes the block immediately.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column {
                Text(
                    "${state.blockedPackageNames.size} apps selected",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Debug diagnostics", style = MaterialTheme.typography.labelLarge)
                    TextButton(onClick = { showDiagnostics = !showDiagnostics }) {
                        Text(if (showDiagnostics) "Hide logs" else "Show logs")
                    }
                }
            }
        }

        if (showDiagnostics) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (diagnosticEntries.isEmpty()) {
                            Text(
                                "No app-blocking events recorded yet.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            diagnosticEntries.asReversed().forEach { entry ->
                                Text(entry, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        when {
            state.isLoading -> item {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
            state.errorMessage != null -> item {
                Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }
            visibleApps.isEmpty() -> item {
                Text("No matching apps found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> items(visibleApps, key = { it.packageName }) { app ->
                AppSelectionRow(
                    app = app,
                    selected = app.packageName in state.blockedPackageNames,
                    onSelectedChange = { selected ->
                        val durationMillis = when (selectedDuration) {
                            "15 minutes" -> 15L * 60L * 1000L
                            "1 hour" -> 60L * 60L * 1000L
                            "24 hours" -> 24L * 60L * 60L * 1000L
                            else -> null
                        }
                        viewModel.updateSelectedApp(app.packageName, selected, durationMillis)
                    }
                )
            }
        }
    }
}

@Composable
private fun AppSelectionRow(
    app: InstalledApp,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(app.appName, fontWeight = FontWeight.Medium)
                Text(
                    app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = selected, onCheckedChange = onSelectedChange)
        }
    }
}

private fun openManufacturerAutostartSettings(context: Context) {
    val manufacturer = Build.MANUFACTURER.lowercase()
    val candidate = when {
        manufacturer.contains("xiaomi") || manufacturer.contains("redmi") || manufacturer.contains("poco") ->
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            )
        manufacturer.contains("oppo") || manufacturer.contains("realme") ->
            Intent().setComponent(
                ComponentName(
                    "com.coloros.safecenter",
                    "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                )
            )
        manufacturer.contains("vivo") || manufacturer.contains("iqoo") ->
            Intent().setComponent(
                ComponentName(
                    "com.iqoo.secure",
                    "com.iqoo.secure.safeguard.PurviewTabActivity"
                )
            )
        else -> null
    }

    val appInfoIntent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")
    )
    if (candidate == null) {
        runCatching { context.startActivity(appInfoIntent) }
        return
    }
    val openedManufacturerPage = runCatching {
        context.startActivity(candidate)
        true
    }.getOrDefault(false)
    if (!openedManufacturerPage) {
        runCatching { context.startActivity(appInfoIntent) }
    }
}
