package com.manvith.dopaminediet.ui.dashboard.screentime

import android.graphics.drawable.Drawable
import android.widget.ImageView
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manvith.dopaminediet.domain.screentime.model.AppUsage
import com.manvith.dopaminediet.domain.screentime.model.ScreenTimeSummary
import com.manvith.dopaminediet.feature.screentime.ScreenTimeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

private val ScreenBackground = Color(0xFF080808)
private val ScreenCard = Color(0xFF191919)
private val ScreenCardRaised = Color(0xFF222222)
private val ScreenText = Color(0xFFF5F5F5)
private val ScreenMuted = Color(0xFF9A9A9A)
private val ScreenBar = Color(0xFF777777)
private val ScreenBarSelected = Color(0xFFE4D5B8)

@Composable
fun ScreenTimeScreen(viewModel: ScreenTimeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ScreenBackground),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Screen Time",
                    color = ScreenText,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(shape = CircleShape, color = ScreenCardRaised) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Usage by day",
                        tint = ScreenMuted,
                        modifier = Modifier.padding(10.dp).size(21.dp)
                    )
                }
            }
        }

        when {
            state.isLoading -> item {
                Box(Modifier.fillMaxWidth().padding(vertical = 44.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ScreenBarSelected)
                }
            }

            !state.hasUsageAccess -> item {
                DarkPanel {
                    Text("Usage access required", color = ScreenText, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Allow Dopamine Diet to access usage data in Android Settings to display your real screen time and app activity.",
                        color = ScreenMuted
                    )
                    Button(onClick = viewModel::openUsageAccessSettings) {
                        Text("Grant usage access")
                    }
                }
            }

            else -> {
                item {
                    DarkPanel(horizontalPadding = 20.dp, verticalPadding = 22.dp) {
                        Text(
                            "TODAY'S SCREEN TIME",
                            color = ScreenMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Text(
                            formatDuration(state.totalUsageMillis),
                            color = ScreenText,
                            fontSize = 37.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Text(
                            "Your total device usage",
                            color = ScreenMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }

                item {
                    WeeklyUsageCard(history = state.history)
                }

                item {
                    Text(
                        "Most Used Apps",
                        color = ScreenText,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (state.mostUsedApps.isEmpty()) {
                    item {
                        DarkPanel {
                            Text("No app usage has been recorded today.", color = ScreenMuted)
                        }
                    }
                } else {
                    items(state.mostUsedApps, key = { it.packageName }) { app ->
                        AppUsageRow(
                            app = app,
                            totalUsageMillis = state.totalUsageMillis
                        )
                    }
                }

                item {
                    DarkPanel {
                        Text("App Management", color = ScreenText, fontWeight = FontWeight.SemiBold)
                        ManagementRow(
                            title = "App Blocking",
                            subtitle = "Choose apps to block",
                            icon = {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = ScreenMuted
                                )
                            }
                        )
                        androidx.compose.foundation.layout.HorizontalDivider(color = Color(0xFF353535))
                        ManagementRow(
                            title = "Website Blocking",
                            subtitle = "Manage blocked websites",
                            icon = {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = ScreenMuted
                                )
                            }
                        )
                    }
                }

                state.errorMessage?.let { message ->
                    item {
                        Text(message, color = Color(0xFFFF8A80), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyUsageCard(history: List<ScreenTimeSummary>) {
    val days = remember(history) {
        history.sortedBy { it.dateStartMillis }.takeLast(7)
    }
    var selectedIndex by remember(days) {
        mutableIntStateOf((days.lastIndex).coerceAtLeast(0))
    }
    val selectedDay = days.getOrNull(selectedIndex)
    val maxUsage = max(1L, days.maxOfOrNull { it.totalForegroundTimeMillis } ?: 1L)

    DarkPanel {
        Text("Daily Usage", color = ScreenText, fontWeight = FontWeight.SemiBold)
        if (days.isEmpty()) {
            Text("Your weekly usage will appear here when Android records it.", color = ScreenMuted)
        } else {
            selectedDay?.let { day ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date(day.dateStartMillis)),
                        color = ScreenMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        formatDuration(day.totalForegroundTimeMillis),
                        color = ScreenText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(132.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEachIndexed { index, day ->
                    val selected = index == selectedIndex
                    val fraction = (day.totalForegroundTimeMillis.toFloat() / maxUsage.toFloat()).coerceIn(0.04f, 1f)
                    Column(
                        modifier = Modifier.weight(1f).clickable { selectedIndex = index },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(17.dp)
                                .fillMaxWidth()
                                .height((92f * fraction).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(if (selected) ScreenBarSelected else ScreenBar)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            SimpleDateFormat("EEE", Locale.getDefault()).format(Date(day.dateStartMillis)),
                            color = if (selected) ScreenText else ScreenMuted,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppUsageRow(app: AppUsage, totalUsageMillis: Long) {
    val context = LocalContext.current
    val icon: Drawable? = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName) }.getOrNull()
    }
    val progress = if (totalUsageMillis > 0L) {
        (app.foregroundTimeMillis.toFloat() / totalUsageMillis.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(ScreenCard).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icon != null) {
            AndroidView(
                factory = { imageContext ->
                    ImageView(imageContext).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        setImageDrawable(icon)
                    }
                },
                update = { it.setImageDrawable(icon) },
                modifier = Modifier.size(40.dp)
            )
        } else {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(ScreenCardRaised),
                contentAlignment = Alignment.Center
            ) {
                Text(app.appName.take(1).uppercase(Locale.getDefault()), color = ScreenText, fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(app.appName, color = ScreenText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text(formatDuration(app.foregroundTimeMillis), color = ScreenMuted, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(Color(0xFF383838))
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(progress).height(5.dp)
                        .clip(CircleShape).background(ScreenBarSelected)
                )
            }
        }
    }
}

@Composable
private fun ManagementRow(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(ScreenCardRaised),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = ScreenText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(subtitle, color = ScreenMuted, fontSize = 11.sp)
        }
        androidx.compose.material3.Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = ScreenMuted
        )
    }
}

@Composable
private fun DarkPanel(
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
    verticalPadding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable Column.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(ScreenCard)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

private fun formatDuration(millis: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis.coerceAtLeast(0L))
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) "${hours}h ${remainingMinutes}m" else "${minutes}m"
}
