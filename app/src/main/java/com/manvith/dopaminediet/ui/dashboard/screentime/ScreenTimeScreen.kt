package com.manvith.dopaminediet.ui.dashboard.screentime

import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manvith.dopaminediet.domain.screentime.model.AppUsage
import com.manvith.dopaminediet.feature.screentime.ScreenTimeViewModel
import java.util.Locale
import java.util.concurrent.TimeUnit

private val ScreenBackground = Color(0xFF080808)
private val PanelBackground = Color(0xFF171717)
private val PrimaryText = Color(0xFFF5F5F5)
private val SecondaryText = Color(0xFF969696)
private val TrackColor = Color(0xFF343434)
private val UsageCyan = Color(0xFF9DECF0)
private val InstagramPink = Color(0xFFFF8198)

@Composable
fun ScreenTimeScreen(
    onOpenAppBlocking: () -> Unit = {},
    onOpenWebsiteBlocking: () -> Unit = {},
    onOpenAppLimits: () -> Unit = {},
    onOpenAllApps: () -> Unit = {},
    viewModel: ScreenTimeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = UsageCyan)
                }
            }

            !state.hasUsageAccess -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = PanelBackground
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Screen time", color = PrimaryText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Usage access required", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Allow Dopamine Diet to access usage data in Android Settings to display your real screen time and app activity.",
                            color = SecondaryText,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                        Button(onClick = viewModel::openUsageAccessSettings) {
                            Text("Grant usage access")
                        }
                    }
                }
            }

            else -> {
                ScreenTimeReferenceCard(
                    totalUsageMillis = state.totalUsageMillis,
                    apps = state.mostUsedApps,
                    onOpenAllApps = onOpenAllApps
                )
                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = Color(0xFFFF8A80),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 12.dp, start = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenTimeReferenceCard(
    totalUsageMillis: Long,
    apps: List<AppUsage>,
    onOpenAllApps: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = PanelBackground
    ) {
        Column(
            modifier = Modifier.padding(start = 21.dp, end = 21.dp, top = 21.dp, bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Screen time",
                    color = PrimaryText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("›", color = SecondaryText, fontSize = 32.sp, lineHeight = 32.sp)
            }

            Spacer(Modifier.height(13.dp))
            Text(
                text = formatDuration(totalUsageMillis),
                color = PrimaryText,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(3.dp))
            Text("Today", color = SecondaryText, fontSize = 17.sp, fontWeight = FontWeight.Medium)

            Spacer(Modifier.height(25.dp))
            HorizontalDivider(color = Color(0xFF303030), thickness = 1.dp)
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Apps", color = PrimaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "More  ›",
                    color = UsageCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onOpenAllApps).padding(6.dp)
                )
            }
            Spacer(Modifier.height(18.dp))

            if (apps.isEmpty()) {
                Text(
                    text = "No app usage has been recorded today.",
                    color = SecondaryText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
            } else {
                val maxAppUsage = apps.maxOfOrNull { it.foregroundTimeMillis }?.coerceAtLeast(1L) ?: 1L
                Column(verticalArrangement = Arrangement.spacedBy(27.dp)) {
                    apps.forEach { app ->
                        ReferenceAppUsageRow(
                            app = app,
                            maxAppUsageMillis = maxAppUsage
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReferenceAppUsageRow(
    app: AppUsage,
    maxAppUsageMillis: Long
) {
    val context = LocalContext.current
    val icon: Drawable? = remember(app.packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(app.packageName)
        }.getOrNull()
    }
    val progress = (
        app.foregroundTimeMillis.toFloat() / maxAppUsageMillis.toFloat()
    ).coerceIn(0.025f, 1f)
    val barColor = if (app.packageName.contains("instagram", ignoreCase = true)) {
        InstagramPink
    } else {
        UsageCyan
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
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
                modifier = Modifier.size(36.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF292929)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    app.appName.take(1).uppercase(Locale.getDefault()),
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = app.appName,
                color = PrimaryText,
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(TrackColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = formatDuration(app.foregroundTimeMillis),
                    color = barColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

private fun formatDuration(millis: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis.coerceAtLeast(0L))
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) "${hours}h ${remainingMinutes}m" else "${minutes}m"
}
