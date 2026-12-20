package com.manvith.dopaminediet.ui.dashboard.screentime

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.accessibility.AccessibilityManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.runtime.getValue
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

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text("App Blocking", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Choose the apps you want Dopamine Diet to block.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    if (state.isAccessibilityServiceEnabled) "Blocking service is enabled"
                    else "Blocking service is not enabled",
                    fontWeight = FontWeight.SemiBold,
                    color = if (state.isAccessibilityServiceEnabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (state.isAccessibilityServiceEnabled)
                        "Selected apps will be intercepted while this service is active."
                    else
                        "Turn on Dopamine Diet App Blocking in Android Accessibility settings. Android requires you to enable this manually.",
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                ) {
                    Text(if (state.isAccessibilityServiceEnabled) "Review accessibility settings" else "Enable accessibility service")
                }
            }
        }
        if (!state.keepBlockingSetupCompleted && showKeepActiveSetup) {
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Keep blocking active", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Some phones stop background services to save battery. These optional steps help Android keep app blocking running.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "1. Battery: open Battery optimization, find Dopamine Diet, and choose No restrictions (or Don’t optimize).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                            }
                        }
                    ) { Text("Open battery optimization settings") }
                    Text(
                        "2. Autostart: allow Dopamine Diet to start automatically if your phone provides this setting. This is commonly relevant on Xiaomi, Oppo, Vivo and Realme. Samsung users can review background battery usage in App info.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(
                        onClick = { openManufacturerAutostartSettings(context) }
                    ) { Text("Open autostart / app settings") }
                    Text(
                        "3. Open Recent apps and lock Dopamine Diet in the Recents screen if your phone supports app locking.",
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
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search installed apps") }
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "${state.blockedPackageNames.size} apps selected",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(4.dp))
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
        if (showDiagnostics) {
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
            Spacer(Modifier.height(6.dp))
        }

        when {
            state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            state.errorMessage != null -> Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
            visibleApps.isEmpty() -> Text("No matching apps found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(visibleApps, key = { it.packageName }) { app ->
                    AppSelectionRow(
                        app = app,
                        selected = app.packageName in state.blockedPackageNames,
                        onSelectedChange = { selected ->
                            viewModel.updateSelectedApp(app.packageName, selected)
                        }
                    )
                }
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
                Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = selected, onCheckedChange = onSelectedChange)
        }
    }
}


private fun openManufacturerAutostartSettings(context: android.content.Context) {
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

    val launchIntent = candidate?.takeIf {
        runCatching { it.resolveActivity(context.packageManager) != null }.getOrDefault(false)
    } ?: Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")
    )
    runCatching { context.startActivity(launchIntent) }
}
