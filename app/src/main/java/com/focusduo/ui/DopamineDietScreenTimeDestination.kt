package com.focusduo.ui

import android.content.pm.PackageManager
import android.widget.ImageView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.mindful.android.nativeapp.data.local.NativeDatabaseProvider
import com.mindful.android.nativeapp.data.local.NativeAppUsageSummary
import com.mindful.android.nativeapp.data.local.entity.NativeAppRestrictionEntity
import com.mindful.android.nativeapp.data.local.entity.NativeRestrictionGroupEntity
import com.mindful.android.nativeapp.data.local.entity.NativeWellbeingEntity
import com.mindful.android.nativeapp.ui.NativeHomeScreen
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import org.json.JSONArray

private val TimeBg = Color(0xFF08090E)
private val TimeCard = Color(0xFF171923)
private val TimeText = Color(0xFFF7F5FC)
private val TimeMuted = Color(0xFFAAAABD)
private val TimeMint = Color(0xFF36DFA0)
@Composable
fun DopamineDietScreenTimeDestination(
    onSaveAppRestriction: (NativeAppRestrictionEntity) -> Unit,
    onDeleteAppRestriction: (String) -> Unit,
    onSaveRestrictionGroup: (NativeRestrictionGroupEntity) -> Unit,
    onDeleteRestrictionGroup: (Long) -> Unit,
    onSaveWellbeing: (NativeWellbeingEntity) -> Unit,
    onRefreshUsage: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { onRefreshUsage() }
    val database = remember(context) { NativeDatabaseProvider.get(context) }
    val excludedAppsJson by database.nativeDashboardDao()
        .observeExcludedAppsJson()
        .collectAsState(initial = "[]")
    val excludedPackages = remember(excludedAppsJson) {
        runCatching {
            val json = JSONArray(excludedAppsJson ?: "[]")
            (0 until json.length()).mapNotNull { index ->
                json.optString(index).takeIf { it.isNotBlank() }
            }.toSet()
        }.getOrDefault(emptySet())
    }
    var openedBlockingTool by remember { mutableStateOf<String?>(null) }

    if (openedBlockingTool != null) {
        NativeHomeScreen(
            dao = database.nativeDashboardDao(),
            focusDao = database.nativeFocusDao(),
            onSaveAppRestriction = onSaveAppRestriction,
            onDeleteAppRestriction = onDeleteAppRestriction,
            onSaveRestrictionGroup = onSaveRestrictionGroup,
            onDeleteRestrictionGroup = onDeleteRestrictionGroup,
            onSaveWellbeing = onSaveWellbeing,
            startOnApps = openedBlockingTool == "apps",
            startOnWebsiteBlock = openedBlockingTool == "websites",
            showInternalNavigation = false,
            forceDopamineDietTheme = true,
            onStandaloneBack = { openedBlockingTool = null }
        )
        return
    }

    // Display 52 complete Monday-to-Sunday weeks, including the current week.
    // The final week's future days naturally remain zero until usage is recorded.
    val historyRange = remember {
        val firstWeek = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val daysSinceMonday = (get(Calendar.DAY_OF_WEEK) + 5) % 7
            add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
            add(Calendar.DAY_OF_YEAR, -51 * 7)
        }
        val end = (firstWeek.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 52 * 7)
        }
        val days = (0 until 52 * 7).map { offset ->
            (firstWeek.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }.timeInMillis
        }
        Triple(firstWeek.timeInMillis, end.timeInMillis, days)
    }

    // Room expands collection parameters inside NOT IN (...). Keep the collection
    // non-empty when no packages are excluded so SQLite does not hide every app.
    val queryExcludedPackages = remember(excludedPackages) {
        excludedPackages.toList().ifEmpty { listOf("__mindful_no_excluded_package__") }
    }
    val usage by database.nativeDashboardDao()
        .observeUsageForRange(historyRange.first, historyRange.second, queryExcludedPackages)
        .collectAsState(initial = emptyList())
    val daily by database.nativeDashboardDao()
        .observeDailyUsageRange(historyRange.first, historyRange.second, queryExcludedPackages)
        .collectAsState(initial = emptyList())

    val visibleUsage = remember(usage, excludedPackages) {
        usage.filterNot { it.packageName in excludedPackages }
    }
    val dailyTotals = remember(daily, historyRange.third) {
        historyRange.third.map { day ->
            daily.firstOrNull { it.dateEpochMillis == day }?.totalScreenTime ?: 0L
        }
    }
    val weeklyTotals = remember(dailyTotals) {
        dailyTotals.chunked(7).map { week -> week.sum() }
    }
    val weekStarts = remember(historyRange.third) {
        historyRange.third.filterIndexed { index, _ -> index % 7 == 0 }
    }
    val historyTotal = weeklyTotals.sum()
    val appRows = remember(visibleUsage) {
        visibleUsage
            .filter { packageName -> context.packageManager.getLaunchIntentForPackage(packageName.packageName) != null }
            .sortedByDescending { it.totalScreenTime }
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize().background(TimeBg),
        contentPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Screen time",
                color = TimeText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            WeeklyScreenTimeChart(
                weeklyTotals = weeklyTotals,
                weekStarts = weekStarts,
                totalScreenTime = historyTotal
            )
        }
        item {
            Text(
                "Apps · last 52 weeks",
                color = TimeText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (appRows.isEmpty()) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = TimeCard)
                ) {
                    Text(
                        "No app usage is available for this period yet. Usage Access must be enabled for Dopamine Diet.",
                        color = TimeMuted,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            items(appRows.size) { index ->
                val app = appRows[index]
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AndroidView(
                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                        factory = { viewContext ->
                            ImageView(viewContext).apply {
                                scaleType = ImageView.ScaleType.FIT_CENTER
                                setPadding(3, 3, 3, 3)
                            }
                        },
                        update = { imageView ->
                            runCatching {
                                imageView.setImageDrawable(
                                    context.packageManager.getApplicationIcon(app.packageName)
                                )
                            }.onFailure {
                                imageView.setImageDrawable(null)
                            }
                        }
                    )
                    Text(
                        appDisplayName(context.packageManager, app.packageName),
                        color = TimeText,
                        modifier = Modifier.weight(1f).padding(start = 11.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        formatScreenDuration(app.totalScreenTime),
                        color = TimeMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        item {
            BlockingActionCard(
                title = "App block",
                description = "Manage app restrictions, timers, launch limits and groups.",
                onClick = { openedBlockingTool = "apps" }
            )
        }
        item {
            BlockingActionCard(
                title = "Website block",
                description = "Manage blocked websites and existing website restrictions.",
                onClick = { openedBlockingTool = "websites" }
            )
        }
    }
}

@Composable
private fun WeeklyScreenTimeChart(
    weeklyTotals: List<Long>,
    weekStarts: List<Long>,
    totalScreenTime: Long
) {
    val maxWeekly = (weeklyTotals.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val dateFormat = remember { SimpleDateFormat("d MMM", Locale.getDefault()) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = TimeCard)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Last 52 weeks", color = TimeMuted, style = MaterialTheme.typography.labelLarge)
            Text(
                formatScreenDuration(totalScreenTime),
                color = TimeText,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Total screen time across the year",
                color = TimeMuted,
                style = MaterialTheme.typography.bodySmall
            )
            Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                val chartHeight = size.height
                val slot = size.width / weeklyTotals.size.coerceAtLeast(1)
                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                    val y = chartHeight * (1f - fraction)
                    drawLine(
                        color = Color(0xFF343640),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(5.dp.toPx(), 5.dp.toPx())
                        )
                    )
                }
                weeklyTotals.forEachIndexed { index, total ->
                    val fraction = (total.toFloat() / maxWeekly.toFloat()).coerceIn(0f, 1f)
                    val barHeight = chartHeight * fraction
                    val barWidth = slot * 0.62f
                    val left = index * slot + (slot - barWidth) / 2f
                    if (barHeight > 0f) {
                        drawRoundRect(
                            color = if (index == weeklyTotals.lastIndex) {
                                Color(0xFFB6BFFF)
                            } else {
                                Color(0xFF777D9E)
                            },
                            topLeft = Offset(left, chartHeight - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    weekStarts.firstOrNull()?.let { dateFormat.format(java.util.Date(it)) } ?: "",
                    color = TimeMuted,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    weekStarts.getOrNull(25)?.let { dateFormat.format(java.util.Date(it)) } ?: "",
                    color = TimeMuted,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    weekStarts.lastOrNull()?.let { dateFormat.format(java.util.Date(it)) } ?: "",
                    color = TimeMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun BlockingActionCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = TimeCard)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = TimeText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(description, color = TimeMuted, style = MaterialTheme.typography.bodySmall)
            }
            Text("›", color = TimeMuted, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

private fun appDisplayName(packageManager: PackageManager, packageName: String): String = runCatching {
    @Suppress("DEPRECATION")
    val info = packageManager.getApplicationInfo(packageName, 0)
    packageManager.getApplicationLabel(info).toString()
}.getOrDefault(packageName)

private fun formatScreenDuration(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val minutes = (safe % 3600L) / 60L
    val days = hours / 24L
    val remainingHours = hours % 24L
    return when {
        days > 0L -> "${days}d ${remainingHours}h"
        hours > 0L -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}
