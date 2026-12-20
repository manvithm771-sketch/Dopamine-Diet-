package com.manvith.dopaminediet.feature.scroll.presentation

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.manvith.dopaminediet.R
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform
import com.manvith.dopaminediet.domain.reelscounter.model.DailyReelCount
import com.manvith.dopaminediet.feature.reelscounter.ReelsCounterViewModel
import com.manvith.dopaminediet.feature.reelsblocking.ReelsBlockingViewModel
import com.manvith.dopaminediet.feature.shortsblocking.ShortsBlockingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PageBackground = Color(0xFF101114)
private val CardBackground = Color(0xFF1B1D22)
private val MutedText = Color(0xFFA5A8B0)
private val Accent = Color(0xFFB7E4C7)

@Composable
fun ScrollScreen(
    onOpenAnalysis: () -> Unit = {},
    onOpenReelsBlocking: () -> Unit = {},
    onOpenShortsBlocking: () -> Unit = {},
    viewModel: ReelsCounterViewModel = hiltViewModel(),
    reelsBlockingViewModel: ReelsBlockingViewModel = hiltViewModel(),
    shortsBlockingViewModel: ShortsBlockingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val reelsBlockingState by reelsBlockingViewModel.uiState.collectAsState()
    val shortsBlockingState by shortsBlockingViewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.reload()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val summary = state.summary
    val total = summary?.totalCount ?: 0
    val brain = brainStateFor(total)
    val today = remember { SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(PageBackground),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Scroll", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(today, color = MutedText, style = MaterialTheme.typography.bodySmall)
                }
                Surface(shape = CircleShape, color = CardBackground) {
                    Text("▦", color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                }
            }
        }
        item {
            DarkCard(Modifier.padding(horizontal = 16.dp)) {
                Text("TODAY'S SHORT-FEED SCROLLS", color = MutedText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(if (state.isLoading && summary == null) "—" else total.toString(), color = Color.White, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text("detected scrolls", color = MutedText, modifier = Modifier.padding(bottom = 9.dp))
                }
                Text(
                    if (state.isAccessibilityEnabled) "Activity detected from supported apps on this device."
                    else "Turn on the Reels Counter accessibility service to start tracking.",
                    color = MutedText, style = MaterialTheme.typography.bodySmall
                )
                if (!state.isAccessibilityEnabled) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = viewModel::openAccessibilitySettings) { Text("Enable tracking", color = Accent) }
                }
                state.errorMessage?.let { Text(it, color = Color(0xFFFF9B9B), style = MaterialTheme.typography.bodySmall) }
            }
        }
        item {
            DarkCard(Modifier.padding(horizontal = 16.dp)) {
                Text("YOUR BRAIN STATE", color = MutedText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painter = painterResource(brain.imageRes), contentDescription = "${brain.label} brain illustration", modifier = Modifier.size(112.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        Text(brain.label, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(brain.description, color = MutedText, style = MaterialTheme.typography.bodySmall)
                        Text("Based on detected scroll interactions", color = Accent, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("This is an app activity indicator, not a medical or cognitive assessment.", color = MutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
        item {
            DarkCard(Modifier.padding(horizontal = 16.dp)) {
                Text("WEEKLY SCROLL ACTIVITY", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("Detected scroll interactions over the last seven days.", color = MutedText, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(14.dp))
                WeeklyActivityChart(state.weeklyHistory)
            }
        }
        item {
            DarkCard(Modifier.padding(horizontal = 16.dp)) {
                Text("PLATFORM ACTIVITY", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                PlatformRow("Instagram", "com.instagram.android", summary?.counts?.get(ReelPlatform.INSTAGRAM) ?: 0)
                Spacer(Modifier.height(12.dp))
                PlatformRow("YouTube", "com.google.android.youtube", summary?.counts?.get(ReelPlatform.YOUTUBE) ?: 0)
                Spacer(Modifier.height(12.dp))
                PlatformRow("Facebook", "com.facebook.katana", summary?.counts?.get(ReelPlatform.FACEBOOK) ?: 0)
                Spacer(Modifier.height(10.dp))
                Text("Estimated scroll events from supported apps. Other scrollable screens may also contribute; these are not verified video views.", color = MutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
        item {
            DarkCard(Modifier.padding(horizontal = 16.dp)) {
                Text("TAKE CONTROL OF SHORT-FORM VIDEO", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Set up separate restrictions for Reels and YouTube Shorts.", color = MutedText, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Reels Blocking", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Instagram and Facebook Reels", color = MutedText, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = reelsBlockingState.settings.isEnabled,
                        onCheckedChange = reelsBlockingViewModel::setEnabled
                    )
                }
                HorizontalDivider(color = Color(0xFF343740))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("YouTube Shorts Blocking", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Restrict the Shorts feed", color = MutedText, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = shortsBlockingState.settings.isEnabled,
                        onCheckedChange = shortsBlockingViewModel::setEnabled
                    )
                }
            }
        }
        item {
            DarkCard(Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Understand your patterns", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Explore a deeper view of your scrolling activity.", color = MutedText, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = onOpenAnalysis) { Text("Analysis  →", color = Accent) }
                }
            }
        }
    }
}


@Composable
private fun WeeklyActivityChart(history: List<DailyReelCount>) {
    val maxCount = (history.maxOfOrNull { it.totalCount } ?: 0).coerceAtLeast(1)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        history.forEach { day ->
            val ratio = day.totalCount.toFloat() / maxCount.toFloat()
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(day.totalCount.toString(), color = MutedText, style = MaterialTheme.typography.labelSmall)
                Box(
                    modifier = Modifier.fillMaxWidth().height(76.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .height((4f + ratio * 68f).dp)
                            .background(Accent, RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                    )
                }
                Text(day.dateKey.takeLast(2), color = MutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun DarkCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardBackground)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) { content() }
    }
}

@Composable
private fun PlatformRow(name: String, packageName: String, count: Int) {
    val context = LocalContext.current
    val appIcon: Drawable? = remember(packageName) { runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull() }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        if (appIcon != null) {
            Image(bitmap = appIcon.toBitmap(96, 96).asImageBitmap(), contentDescription = "$name app icon", modifier = Modifier.size(38.dp))
        } else {
            Box(Modifier.size(38.dp).background(Color(0xFF30333A), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(name, color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(count.toString(), color = Accent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

private data class BrainState(val label: String, val description: String, val imageRes: Int)

private fun brainStateFor(count: Int): BrainState = when {
    count <= 20 -> BrainState("Fresh", "Your detected scrolling activity is currently low.", R.drawable.fresh)
    count <= 50 -> BrainState("Mildly Distracted", "A few more scroll interactions have been detected.", R.drawable.tired)
    count <= 100 -> BrainState("Distracted", "Your scrolling activity has increased today.", R.drawable.distracted)
    count <= 150 -> BrainState("Confused", "Your detected scrolling activity is in a higher range.", R.drawable.confused)
    count <= 200 -> BrainState("Unfocused", "Many scroll interactions have been detected today.", R.drawable.dull)
    else -> BrainState("Overloaded", "Your detected scrolling activity is in the highest range.", R.drawable.overloaded)
}
