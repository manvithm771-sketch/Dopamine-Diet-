package com.reeltracker.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.reeltracker.service.BrainRot
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeltracker.model.DailyReelCount
import com.reeltracker.model.DayStats
import com.reeltracker.model.PeriodCounts
import com.reeltracker.model.UsageOverview

enum class Tracking { On, Stalled, Off }

private val tnum = TextStyle(fontFeatureSettings = "tnum")

@Composable
fun TodayScreen(
    now: Long,
    stats: DayStats,
    usageOverview: UsageOverview,
    lastEventAt: Long?,
    dailyCounts: List<DailyReelCount>,
    tracking: Tracking,
    is24h: Boolean,
    exportMessage: String?,
    onOpenAccessibility: () -> Unit,
    onExport: () -> Unit,
    onAddWidget: () -> Unit,
) {
    val p = LocalPalette.current
    val clock = Clock(is24h)
    val bars = WindowInsets.systemBars.asPaddingValues()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp,
            top = bars.calculateTopPadding() + 16.dp,
            bottom = bars.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Header(now, clock, tracking, onOpenAccessibility) }
        if (tracking != Tracking.On) item { TrackingCard(tracking, onOpenAccessibility) }
        item { BrainCard(stats.count + stats.shortsCount, onAddWidget) }
        item { Hero(stats.count, stats.shortsCount, lastEventAt, now, clock) }
        item { WeeklyScrollChart(now, dailyCounts) }
        item { PeriodPanel("This Month", usageOverview.thisMonth) }
        item { PeriodPanel("Total", usageOverview.total) }
        item { Footer(exportMessage, onExport) }
    }
}



@Composable
private fun WeeklyScrollChart(now: Long, dailyCounts: List<DailyReelCount>) {
    val p = LocalPalette.current
    val zone = java.time.ZoneId.systemDefault()
    val today = java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val monday = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
    val countsByDay = dailyCounts.associate { it.day to it.total }
    val days = (0..6).map { offset ->
        val date = monday.plusDays(offset.toLong())
        Triple(
            date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault()),
            date.toString(),
            countsByDay[date.toString()] ?: 0,
        )
    }
    val maxCount = days.maxOfOrNull { it.third }?.coerceAtLeast(1) ?: 1
    Panel("This week") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { (dayLabel, _, count) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
                    Box(
                        modifier = Modifier.fillMaxWidth().height(104.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        val barHeight = if (count == 0) 3.dp else (count.toFloat() / maxCount * 96f).coerceAtLeast(5f).dp
                        Box(
                            modifier = Modifier.fillMaxWidth(0.62f).height(barHeight)
                                .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                .background(p.accent),
                        )
                    }
                    Text(dayLabel.take(3), style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun PeriodPanel(title: String, counts: PeriodCounts) {
    Panel(title) {
        PlatformCountLine("com.instagram.android", counts.instagramReels)
        Spacer(Modifier.height(10.dp))
        PlatformCountLine("com.google.android.youtube", counts.youtubeShorts)
    }
}

@Composable
private fun PlatformCountLine(packageName: String, count: Int) {
    val context = LocalContext.current
    val icon = remember(context, packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(packageName).toBitmap().asImageBitmap()
        }.getOrNull()
    }
    val p = LocalPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            count.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = p.textPrimary,
        )
    }
}

@Composable
private fun Header(now: Long, clock: Clock, tracking: Tracking, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    clock.clock(now),
                    style = tnum.copy(fontSize = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
                    color = p.textPrimary,
                )
                clock.amPm(now)?.let {
                    Text(
                        " $it",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.textSecondary,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
            }
        }
        StatusPill(tracking, onClick, Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun StatusPill(tracking: Tracking, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val (dot, label) = when (tracking) {
        Tracking.On -> p.good to "Tracking"
        Tracking.Stalled -> p.accent to "Not running"
        Tracking.Off -> p.accent to "Off"
    }
    Row(
        modifier
            .clip(CircleShape)
            .background(p.card)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tracking == Tracking.On) PulsingDot(dot) else Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(7.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = p.textPrimary)
    }
}

@Composable
internal fun PulsingDot(color: Color) {
    val a = rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "alpha",
    )
    Box(Modifier.size(8.dp).alpha(a.value).clip(CircleShape).background(color))
}

@Composable
private fun TrackingCard(tracking: Tracking, onClick: () -> Unit) {
    val p = LocalPalette.current
    Panel(if (tracking == Tracking.Off) "Tracking is off" else "Tracking stopped") {
        Text(
            if (tracking == Tracking.Off) {
                "Turn on Brainrot in Accessibility settings. It reads which list scrolled and its position, nothing else."
            } else {
                "The service is enabled but isn't running. The system probably stopped it to save battery. Turn it off and on again in Accessibility settings, and set battery use for Brainrot to Unrestricted."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = p.textSecondary,
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = Color.White),
        ) { Text("Open Accessibility settings") }
    }
}

@Composable
private fun Hero(count: Int, shortsCount: Int, lastEventAt: Long?, now: Long, clock: Clock) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlatformHeroIcon("com.instagram.android", count)
            Spacer(Modifier.width(44.dp))
            PlatformHeroIcon("com.google.android.youtube", shortsCount)
        }
    }
}

@Composable
private fun PlatformHeroIcon(packageName: String, count: Int) {
    val context = LocalContext.current
    val icon = remember(context, packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(packageName).toBitmap().asImageBitmap()
        }.getOrNull()
    }
    val p = LocalPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                modifier = Modifier.size(54.dp),
            )
        }
        Text(
            count.toString(),
            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
            color = p.textPrimary,
        )
    }
}

/**
 * Today's brain, the same sprite the overlay and the widget show, with the way to put that
 * widget on the home screen.
 */
@Composable
private fun BrainCard(count: Int, onAddWidget: () -> Unit) {
    val p = LocalPalette.current
    val stage = BrainRot.stage(count)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Crossfade(targetState = stage, label = "brain") { s ->
            Image(
                painter = painterResource(BrainRot.sprite(s)),
                contentDescription = "Brain: ${BrainRot.label(s)}",
                modifier = Modifier.size(width = 58.dp, height = 48.dp),
            )
        }
        androidx.compose.animation.AnimatedContent(
            targetState = count,
            label = "brain-count",
        ) { displayedCount ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(p.card)
                    .padding(horizontal = 18.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    displayedCount.toString(),
                    style = TextStyle(fontSize = 23.sp, fontWeight = FontWeight.SemiBold),
                    color = p.textPrimary,
                )
            }
        }
        TextButton(
            onClick = onAddWidget,
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
        ) {
            Text("Add brain widget", color = p.textMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun Footer(exportMessage: String?, onExport: () -> Unit) {
    val p = LocalPalette.current
    Column(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        TextButton(onClick = onExport) {
            Text("Export debug capture", color = p.textSecondary)
        }
        exportMessage?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = p.textMuted)
        }
        Spacer(Modifier.height(4.dp))
        Text("All activity counts are stored locally on this phone.", style = MaterialTheme.typography.bodySmall, color = p.textMuted)
    }
}

@Composable
internal fun Panel(title: String, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(p.card)
            .padding(18.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = p.textPrimary)
        Spacer(Modifier.height(14.dp))
        content()
    }
}
