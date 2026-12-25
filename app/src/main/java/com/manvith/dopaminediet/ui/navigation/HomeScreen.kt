package com.manvith.dopaminediet.ui.navigation

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform
import com.manvith.dopaminediet.feature.screentime.ScreenTimeUiState
import com.manvith.dopaminediet.feature.screentime.ScreenTimeViewModel
import com.manvith.dopaminediet.feature.shortform.ReelsCounterUiState
import com.manvith.dopaminediet.feature.shortform.ReelsCounterViewModel
import com.manvith.dopaminediet.ui.dashboard.screentime.ReferenceAppUsageRow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

private val ScreenBackground = Color(0xFF080808)
private val PanelBackground = Color(0xFF171717)
private val PrimaryText = Color(0xFFF5F5F5)
private val SecondaryText = Color(0xFF969696)
private val DividerColor = Color(0xFF303030)
private val UsageCyan = Color(0xFF9DECF0)
private val InstagramPink = Color(0xFFFF8198)
private val ErrorText = Color(0xFFFF8A80)

private const val HOME_TOP_APPS = 3

/** Start destination: today's screen time, today's reels/shorts, and shortcuts to the controls. */
@Composable
fun HomeScreen(
    onOpenScreenTime: () -> Unit = {},
    onOpenScroll: () -> Unit = {},
    onOpenAppBlocking: () -> Unit = {},
    onOpenWebsiteBlocking: () -> Unit = {},
    onOpenAppLimits: () -> Unit = {},
    screenTimeViewModel: ScreenTimeViewModel = hiltViewModel(),
    reelsCounterViewModel: ReelsCounterViewModel = hiltViewModel()
) {
    val screenTimeState by screenTimeViewModel.uiState.collectAsStateWithLifecycle()
    val reelsState by reelsCounterViewModel.uiState.collectAsStateWithLifecycle()
    var today by remember { mutableStateOf(LocalDate.now()) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, screenTimeViewModel, reelsCounterViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                today = LocalDate.now()
                screenTimeViewModel.refresh()
                reelsCounterViewModel.reload()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    HomeContent(
        today = today,
        screenTimeState = screenTimeState,
        reelsState = reelsState,
        onGrantUsageAccess = screenTimeViewModel::openUsageAccessSettings,
        onEnableReelsCounter = reelsCounterViewModel::openAccessibilitySettings,
        onOpenScreenTime = onOpenScreenTime,
        onOpenScroll = onOpenScroll,
        onOpenAppBlocking = onOpenAppBlocking,
        onOpenWebsiteBlocking = onOpenWebsiteBlocking,
        onOpenAppLimits = onOpenAppLimits
    )
}

@Composable
internal fun HomeContent(
    today: LocalDate,
    screenTimeState: ScreenTimeUiState,
    reelsState: ReelsCounterUiState,
    onGrantUsageAccess: () -> Unit,
    onEnableReelsCounter: () -> Unit,
    onOpenScreenTime: () -> Unit,
    onOpenScroll: () -> Unit,
    onOpenAppBlocking: () -> Unit,
    onOpenWebsiteBlocking: () -> Unit,
    onOpenAppLimits: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ScreenBackground),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.padding(start = 4.dp, bottom = 4.dp)) {
                Text("Home", color = PrimaryText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    today.format(DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.getDefault())),
                    color = SecondaryText,
                    fontSize = 14.sp
                )
            }
        }
        item { ScreenTimeCard(screenTimeState, onOpenScreenTime, onGrantUsageAccess) }
        item { ShortFormCard(today, reelsState, onOpenScroll, onEnableReelsCounter) }
        item {
            Text(
                "Quick access",
                color = PrimaryText,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAccessRow {
                    QuickAccessTile("App blocking", "Block distracting apps", onOpenAppBlocking, Modifier.weight(1f))
                    QuickAccessTile("Website blocking", "Block distracting sites", onOpenWebsiteBlocking, Modifier.weight(1f))
                }
                QuickAccessRow {
                    QuickAccessTile("App limits", "Set daily time limits", onOpenAppLimits, Modifier.weight(1f))
                    QuickAccessTile("Screen time", "See today's usage", onOpenScreenTime, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ScreenTimeCard(
    state: ScreenTimeUiState,
    onOpen: () -> Unit,
    onGrantUsageAccess: () -> Unit
) {
    // Keep existing figures on screen while a resume refresh is running.
    val hasData = state.totalUsageMillis > 0L || state.mostUsedApps.isNotEmpty()

    HomeCard(title = "Screen time", onOpen = onOpen) {
        when {
            state.isLoading && !hasData -> LoadingRow()

            !state.hasUsageAccess -> PermissionPrompt(
                message = "Allow usage access to see today's screen time and top apps.",
                action = "Grant usage access",
                onClick = onGrantUsageAccess
            )

            state.errorMessage != null && !hasData ->
                Text(state.errorMessage, color = ErrorText, fontSize = 14.sp)

            else -> {
                BigNumber(formatDuration(state.totalUsageMillis))
                Text("Today", color = SecondaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = DividerColor)
                Spacer(Modifier.height(18.dp))

                val topApps = state.mostUsedApps
                    .sortedByDescending { it.foregroundTimeMillis }
                    .take(HOME_TOP_APPS)
                if (topApps.isEmpty()) {
                    Text("No app usage has been recorded today.", color = SecondaryText, fontSize = 14.sp)
                } else {
                    val maxUsage = topApps.first().foregroundTimeMillis.coerceAtLeast(1L)
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        topApps.forEach { ReferenceAppUsageRow(app = it, maxAppUsageMillis = maxUsage) }
                    }
                }
                state.errorMessage?.let {
                    Text(it, color = ErrorText, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                }
            }
        }
    }
}

@Composable
private fun ShortFormCard(
    today: LocalDate,
    state: ReelsCounterUiState,
    onOpen: () -> Unit,
    onEnableReelsCounter: () -> Unit
) {
    // The counter only re-emits on a new scroll, so after midnight it can still hold yesterday.
    val summary = state.summary?.takeIf { it.dateKey == today.toString() }

    HomeCard(title = "Reels & Shorts", onOpen = onOpen) {
        when {
            state.isLoading -> LoadingRow()

            state.errorMessage != null && state.summary == null ->
                Text(state.errorMessage, color = ErrorText, fontSize = 14.sp)

            else -> {
                BigNumber((summary?.totalCount ?: 0).toString())
                Text("Today, estimated", color = SecondaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = DividerColor)
                Spacer(Modifier.height(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ReelPlatform.entries.forEach { platform ->
                        PlatformCountRow(platform, summary?.counts?.get(platform) ?: 0)
                    }
                }
                if (!state.isAccessibilityEnabled) {
                    Spacer(Modifier.height(16.dp))
                    PermissionPrompt(
                        message = "Counting is off. Turn on the reels counter in Accessibility settings.",
                        action = "Open settings",
                        onClick = onEnableReelsCounter
                    )
                }
            }
        }
    }
}

@Composable
private fun PlatformCountRow(platform: ReelPlatform, count: Int) {
    val context = LocalContext.current
    val icon = remember(platform) {
        runCatching<Drawable> { context.packageManager.getApplicationIcon(platform.packageName) }
            .getOrNull()?.toBitmap(96, 96)?.asImageBitmap()
    }
    val label = when (platform) {
        ReelPlatform.INSTAGRAM -> "Instagram Reels"
        ReelPlatform.YOUTUBE -> "YouTube Shorts"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (icon != null) {
            Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(36.dp))
        } else {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF292929)),
                contentAlignment = Alignment.Center
            ) {
                Text(platform.displayName.take(1), color = PrimaryText, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            label,
            color = PrimaryText,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            count.toString(),
            color = if (platform == ReelPlatform.INSTAGRAM) InstagramPink else UsageCyan,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun HomeCard(title: String, onOpen: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = PanelBackground
    ) {
        Column(Modifier.padding(bottom = 22.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = "Open $title", onClick = onOpen)
                    .padding(start = 21.dp, end = 21.dp, top = 16.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, color = PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("›", color = SecondaryText, fontSize = 32.sp, lineHeight = 32.sp)
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 21.dp)) { content() }
        }
    }
}

@Composable
private fun BigNumber(text: String) {
    Text(text, color = PrimaryText, fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold)
}

@Composable
private fun LoadingRow() {
    Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = UsageCyan)
    }
}

@Composable
private fun PermissionPrompt(message: String, action: String, onClick: () -> Unit) {
    Column {
        Text(message, color = SecondaryText, fontSize = 14.sp, lineHeight = 20.sp)
        TextButton(onClick = onClick, contentPadding = PaddingValues(0.dp)) {
            Text(action, color = UsageCyan, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun QuickAccessRow(content: @Composable RowScope.() -> Unit) {
    // Equal tile heights even when one label wraps.
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun QuickAccessTile(title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(22.dp),
        color = PanelBackground
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = PrimaryText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = SecondaryText, fontSize = 13.sp, lineHeight = 17.sp)
        }
    }
}

private fun formatDuration(millis: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis.coerceAtLeast(0L))
    val hours = minutes / 60
    return if (hours > 0) "${hours}h ${minutes % 60}m" else "${minutes}m"
}
