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
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.activity.compose.setContent
import com.manvith.dopaminediet.ui.dashboard.screentime.BlockedAppScreen
import com.manvith.dopaminediet.ui.theme.DopamineDietTheme

@AndroidEntryPoint
class BlockedAppActivity : ComponentActivity() {

    @Inject lateinit var getBlockedApps: GetBlockedAppsUseCase
    @Inject lateinit var appLimitEnforcer: AppLimitEnforcer

    private var blockedPackageName: String = ""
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
        ruleMonitorJob = lifecycleScope.launch {
            while (isActive && !isFinishing) {
                val stillBlocked = runCatching {
                    blockedPackageName in getBlockedApps() ||
                        appLimitEnforcer.hasReachedLimit(blockedPackageName)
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
        val appName = runCatching {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
        }.getOrDefault("This app")

        setContent {
            DopamineDietTheme {
                BlockedAppScreen(appName = appName) {
                    returnToHome()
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
        private const val RULE_REFRESH_INTERVAL_MS = 1_000L
    }
}
