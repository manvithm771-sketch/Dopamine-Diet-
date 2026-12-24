package com.manvith.dopaminediet.ui.dashboard.screentime

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manvith.dopaminediet.feature.screentime.ScreenTimeViewModel

@Composable
fun AllAppsScreen(
    onBack: () -> Unit,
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
            .background(Color(0xFF080808))
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text("‹", color = Color.White, fontSize = 32.sp)
            }
            Text(
                text = "All apps",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Today's screen time",
            color = Color(0xFF969696),
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 12.dp, top = 5.dp, bottom = 16.dp)
        )

        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF9DECF0))
                }
            }
            !state.hasUsageAccess -> {
                Text(
                    "Usage access is required. Grant it from the Screen time page to view app activity.",
                    color = Color(0xFFA5A5A5),
                    modifier = Modifier.padding(12.dp)
                )
            }
            state.mostUsedApps.isEmpty() -> {
                Text(
                    "No app usage has been recorded today.",
                    color = Color(0xFFA5A5A5),
                    modifier = Modifier.padding(12.dp)
                )
            }
            else -> {
                val maxAppUsage = state.mostUsedApps.maxOfOrNull { it.foregroundTimeMillis }
                    ?.coerceAtLeast(1L) ?: 1L
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(
                        items = state.mostUsedApps.sortedByDescending { it.foregroundTimeMillis },
                        key = { it.packageName }
                    ) { app ->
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
