package com.manvith.dopaminediet.platform.appblocking

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.manvith.dopaminediet.domain.appblocking.usecase.GetBlockedAppsUseCase
import com.manvith.dopaminediet.platform.applimits.AppLimitEnforcer
import com.manvith.dopaminediet.platform.shortformblocking.ReelsBlocker
import com.manvith.dopaminediet.platform.shortformblocking.ShortsBlocker
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.manvith.dopaminediet.ui.dashboard.screentime.BlockedAppScreen
import com.manvith.dopaminediet.ui.theme.DopamineDietTheme

@AndroidEntryPoint
class BlockedAppActivity : ComponentActivity() {

    @Inject lateinit var getBlockedApps: GetBlockedAppsUseCase
    @Inject lateinit var appLimitEnforcer: AppLimitEnforcer
    @Inject lateinit var reelsBlocker: ReelsBlocker
    @Inject lateinit var shortsBlocker: ShortsBlocker

    private var blockedPackageName: String = ""
    private var blockType: String = BLOCK_TYPE_APP
    private var ruleMonitorJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                returnToHome()
            }
        })
        showBlockedApp(intent)
        monitorRuleUntilReleased()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        showBlockedApp(intent)
        monitorRuleUntilReleased()
    }

    private fun monitorRuleUntilReleased() {
        ruleMonitorJob?.cancel()
        blockedPackageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        blockType = intent.getStringExtra(EXTRA_BLOCK_TYPE) ?: BLOCK_TYPE_APP
        ruleMonitorJob = lifecycleScope.launch {
            while (isActive && !isFinishing) {
                val stillBlocked = runCatching {
                    when (blockType) {
                        BLOCK_TYPE_REELS -> reelsBlocker.shouldBlock(blockedPackageName)
                        BLOCK_TYPE_SHORTS -> shortsBlocker.shouldBlock(blockedPackageName)
                        else -> blockedPackageName in getBlockedApps() ||
                            appLimitEnforcer.hasReachedLimit(blockedPackageName)
                    }
                }.getOrDefault(true)

                if (!stillBlocked) {
                    // Do not reveal the previously blocked app underneath this
                    // Activity when a rule expires or is removed.
                    returnToHome()
                    return@launch
                }
                delay(RULE_REFRESH_INTERVAL_MS)
            }
        }
    }

    private fun showBlockedApp(blockIntent: Intent) {
        val packageName = blockIntent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        blockType = blockIntent.getStringExtra(EXTRA_BLOCK_TYPE) ?: BLOCK_TYPE_APP
        val appName = runCatching {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
        }.getOrDefault("This app")

        setContent {
            DopamineDietTheme {
                if (blockType == BLOCK_TYPE_REELS || blockType == BLOCK_TYPE_SHORTS) {
                    ShortFormBlockedScreen(
                        title = if (blockType == BLOCK_TYPE_REELS) "Reels Blocked" else "Shorts Blocked",
                        platform = if (blockType == BLOCK_TYPE_REELS) "Instagram" else "YouTube"
                    ) { returnToHome() }
                } else {
                    BlockedAppScreen(appName = appName) { returnToHome() }
                }
            }
        }
    }

    private fun returnToHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_blocked_package_name"
        const val EXTRA_BLOCK_TYPE = "extra_block_type"
        private const val BLOCK_TYPE_APP = "app"
        private const val BLOCK_TYPE_REELS = "reels"
        private const val BLOCK_TYPE_SHORTS = "shorts"
        private const val RULE_REFRESH_INTERVAL_MS = 1_000L
    }
}

@androidx.compose.runtime.Composable
private fun ShortFormBlockedScreen(
    title: String,
    platform: String,
    onLeave: () -> Unit
) {
    androidx.compose.foundation.layout.Box(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color(0xFF101114)),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = androidx.compose.ui.Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(18.dp)
        ) {
            androidx.compose.material3.Text(
                text = "DOPAMINE DIET",
                color = androidx.compose.ui.graphics.Color(0xFF9BE7B0),
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge
            )
            androidx.compose.material3.Text(
                text = title,
                color = androidx.compose.ui.graphics.Color.White,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
            )
            androidx.compose.material3.Text(
                text = "$platform short-form content is blocked by Dopamine Diet.",
                color = androidx.compose.ui.graphics.Color(0xFFB9BBC2),
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            androidx.compose.material3.Button(onClick = onLeave) {
                androidx.compose.material3.Text("Leave $platform")
            }
        }
    }
}
