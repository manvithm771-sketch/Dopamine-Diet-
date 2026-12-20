package com.manvith.dopaminediet.platform.appblocking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.PixelFormat
import android.os.SystemClock
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.manvith.dopaminediet.domain.appblocking.usecase.GetBlockedAppsUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.ObserveBlockedAppsUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AppBlockingAccessibilityService : AccessibilityService() {
    @Inject lateinit var observeBlockedApps: ObserveBlockedAppsUseCase
    @Inject lateinit var getBlockedApps: GetBlockedAppsUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    @Volatile private var blockedPackages: Set<String> = emptySet()
    @Volatile private var blocklistLoaded = false
    private val lastBlockedAt = mutableMapOf<String, Long>()
    private var overlayView: View? = null
    private var windowManager: WindowManager? = null
    private var defaultLauncherPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        defaultLauncherPackage = runCatching {
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            packageManager.resolveActivity(home, 0)?.activityInfo?.packageName
        }.getOrNull()

        serviceScope.launch {
            runCatching { getBlockedApps() }
                .onSuccess {
                    blockedPackages = it
                    blocklistLoaded = true
                    log("Service connected; initial blocklist loaded (" + it.size + " apps)")
                }
                .onFailure { log("Initial blocklist read failed: " + it.message) }

            observeBlockedApps().collect {
                blockedPackages = it
                blocklistLoaded = true
                log("Blocklist updated (" + it.size + " apps)")
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: run {
            log("Ignored event type=" + event.eventType + ": package unavailable")
            return
        }
        log("Event type=" + event.eventType + ", package=" + packageName)

        if (isIgnoredPackage(packageName)) {
            log("Ignored package=" + packageName)
            return
        }
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) return

        if (!blocklistLoaded) {
            serviceScope.launch {
                val latest = runCatching { getBlockedApps() }.getOrElse {
                    log("Fallback blocklist read failed: " + it.message)
                    emptySet()
                }
                blockedPackages = latest
                blocklistLoaded = true
                evaluateForegroundPackage(packageName, latest)
            }
        } else {
            evaluateForegroundPackage(packageName, blockedPackages)
        }
    }

    private fun evaluateForegroundPackage(packageName: String, blocked: Set<String>) {
        if (packageName !in blocked) {
            if (overlayView != null) {
                removeBlockingOverlay()
                log("Overlay dismissed; foreground package=" + packageName + " is not blocked")
            }
            return
        }

        val now = SystemClock.elapsedRealtime()
        val previous = lastBlockedAt[packageName]
        if (previous != null && now - previous < BLOCK_COOLDOWN_MS) {
            log("Ignored repeat block for " + packageName + ": cooldown active")
            return
        }
        lastBlockedAt[packageName] = now
        lastBlockedAt.entries.removeAll { now - it.value > COOLDOWN_RETENTION_MS }
        log("BLOCKED package=" + packageName)

        val homeSuccess = runCatching { performGlobalAction(GLOBAL_ACTION_HOME) }.getOrDefault(false)
        log("Home action success=" + homeSuccess)

        val overlaySuccess = runCatching {
            showBlockingOverlay(packageName)
            overlayView != null
        }.getOrDefault(false)
        log("Overlay action success=" + overlaySuccess)

        val activitySuccess = runCatching {
            startActivity(
                Intent(this, BlockedAppActivity::class.java)
                    .putExtra(BlockedAppActivity.EXTRA_PACKAGE_NAME, packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
            true
        }.getOrDefault(false)
        log("Activity fallback success=" + activitySuccess)
    }

    private fun isIgnoredPackage(packageName: String): Boolean {
        if (packageName == applicationContext.packageName) return true
        if (packageName == "com.android.systemui" || packageName == defaultLauncherPackage) return true
        if (packageName.contains("inputmethod", ignoreCase = true) ||
            packageName.contains("keyboard", ignoreCase = true)
        ) return true
        return packageName.startsWith("com.google.android.inputmethod") ||
            packageName.startsWith("com.samsung.android.honeyboard") ||
            packageName.startsWith("com.swiftkey")
    }

    private fun showBlockingOverlay(packageName: String) {
        if (overlayView != null) return
        val appName = runCatching {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
        }.getOrDefault("This app")
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 56, 48, 56)
            setBackgroundColor(0xFFF7F3EA.toInt())
            addView(TextView(context).apply {
                text = appName
                textSize = 25f
                setTextColor(0xFF242424.toInt())
                gravity = Gravity.CENTER
            })
            addView(TextView(context).apply {
                text = "This app is on your blocked list. Take a mindful pause."
                textSize = 16f
                setTextColor(0xFF424242.toInt())
                gravity = Gravity.CENTER
                setPadding(0, 20, 0, 24)
            })
            addView(Button(context).apply {
                text = "Go home"
                setOnClickListener {
                    removeBlockingOverlay()
                    performGlobalAction(GLOBAL_ACTION_HOME)
                }
            })
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }
        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        manager.addView(content, params)
        windowManager = manager
        overlayView = content
    }

    private fun removeBlockingOverlay() {
        val view = overlayView ?: return
        runCatching { windowManager?.removeView(view) }
        overlayView = null
    }

    private fun log(message: String) = Log.d(TAG, message)

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        removeBlockingOverlay()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "AppBlock"
        private const val BLOCK_COOLDOWN_MS = 1_500L
        private const val COOLDOWN_RETENTION_MS = 60_000L
    }
}
