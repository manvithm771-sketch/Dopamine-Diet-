package com.manvith.dopaminediet.platform.appblocking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager
import com.manvith.dopaminediet.domain.appblocking.usecase.GetBlockedAppsUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.ObserveBlockedAppsUseCase
import com.manvith.dopaminediet.platform.applimits.AppLimitEnforcer
import com.manvith.dopaminediet.platform.shortformblocking.ReelsBlocker
import com.manvith.dopaminediet.platform.shortformblocking.ShortsBlocker
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AppBlockingAccessibilityService : AccessibilityService() {
    @Inject lateinit var observeBlockedApps: ObserveBlockedAppsUseCase
    @Inject lateinit var getBlockedApps: GetBlockedAppsUseCase
    @Inject lateinit var appLimitEnforcer: AppLimitEnforcer
    @Inject lateinit var reelsBlocker: ReelsBlocker
    @Inject lateinit var shortsBlocker: ShortsBlocker

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val foregroundPackageEvents = Channel<String>(Channel.CONFLATED)
    @Volatile private var currentForegroundPackage: String? = null
    private var lastEnforcedPackage: String? = null
    @Volatile private var blockedPackages: Set<String> = emptySet()
    @Volatile private var blocklistLoaded = false
    private val lastBlockedAt = mutableMapOf<String, Long>()
    private val shortFormChecksInFlight = mutableSetOf<String>()
    private var defaultLauncherPackage: String? = null
    private var inputMethodPackages: Set<String> = emptySet()
    private var serviceCollectorsStarted = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        defaultLauncherPackage = runCatching {
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo?.packageName
        }.getOrNull()
        inputMethodPackages = runCatching {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                .enabledInputMethodList.map { it.packageName }.toSet()
        }.getOrDefault(emptySet())

        AppBlockingDiagnostics.record("Service connected; loading saved blocklist")
        lastEnforcedPackage = null
        // Android may reconnect an AccessibilityService instance. Keep exactly
        // one serialized event consumer and one DataStore collector per instance.
        if (serviceCollectorsStarted) {
            AppBlockingDiagnostics.record("Service reconnect ignored; collectors already active")
            return
        }
        serviceCollectorsStarted = true

        serviceScope.launch {
            foregroundPackageEvents.receiveAsFlow().collect { packageName ->
                evaluateForegroundPackage(packageName)
            }
        }
        serviceScope.launch {
            // Read the persisted snapshot before subscribing to live updates.
            runCatching { getBlockedApps() }
                .onSuccess { packages ->
                    blockedPackages = packages
                    blocklistLoaded = true
                    AppBlockingDiagnostics.record("Blocklist loaded; size=${packages.size}")
                    currentForegroundPackage?.let { foregroundPackageEvents.trySend(it) }
                }
                .onFailure { error ->
                    AppBlockingDiagnostics.record("Blocklist initial read failed: ${error.message}")
                }

            // DataStore Flow immediately emits its current value and then live changes.
            observeBlockedApps().collect { packages ->
                blockedPackages = packages
                blocklistLoaded = true
                AppBlockingDiagnostics.record("Blocklist flow updated; size=${packages.size}")
                currentForegroundPackage?.let { foregroundPackageEvents.trySend(it) }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) {
            AppBlockingDiagnostics.record("Event ignored; reason=null event")
            return
        }

        val eventPackage = event.packageName?.toString()
        val rootPackage = if (eventPackage == null) {
            runCatching { rootInActiveWindow?.packageName?.toString() }.getOrNull()
        } else null
        val packageName = eventPackage ?: rootPackage
        AppBlockingDiagnostics.record(
            "Event type=${event.eventType}; package=${packageName ?: "unknown"}"
        )

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED
        ) {
            AppBlockingDiagnostics.record(
                "Decision=ignored; reason=unsupported event type ${event.eventType}"
            )
            return
        }

        if (packageName == null) {
            AppBlockingDiagnostics.record(
                "Decision=ignored; reason=package unavailable for window event"
            )
            return
        }

        // Returning to the launcher ends the previous enforcement session.
        // This allows a later fresh launch attempt for the same blocked app
        // to be intercepted again.
        if (packageName == defaultLauncherPackage) {
            lastEnforcedPackage = null
            currentForegroundPackage = null
            AppBlockingDiagnostics.record("Enforcement state reset; reason=launcher foreground")
            return
        }

        if (evaluateShortFormBlocking(packageName)) return

        val ignoredReason = ignoredPackageReason(packageName)
        if (ignoredReason != null) {
            AppBlockingDiagnostics.record(
                "Decision=ignored; package=$packageName; reason=$ignoredReason"
            )
            return
        }

        // App enforcement only needs foreground-window transitions. Content
        // and scroll events remain available to the separate short-form detector.
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) return

        currentForegroundPackage = packageName
        foregroundPackageEvents.trySend(packageName)

    }


    /**
     * Detects the vertical short-video action rail rather than relying on the
     * persistent "Reels"/"Shorts" navigation label. A candidate must expose the
     * feed marker and at least two vertically separated action controls on the
     * right side of the display (the layout shared by the short-video viewers).
     *
     * This is intentionally conservative: accessibility trees differ between
     * app versions, so an uncertain screen is left usable instead of blocking
     * an ordinary app screen.
     */
    private fun evaluateShortFormBlocking(packageName: String): Boolean {
        val platform = when (packageName) {
            "com.instagram.android", "com.facebook.katana" -> "reels"
            "com.google.android.youtube" -> "shorts"
            else -> return false
        }

        val root = runCatching { rootInActiveWindow }.getOrNull() ?: return false
        val metrics = resources.displayMetrics
        val screenWidth = metrics.widthPixels
        val screenHeight = metrics.heightPixels
        if (screenWidth <= 0 || screenHeight <= 0) {
            root.recycle()
            return false
        }

        var markerFound = false
        val actionControls = mutableListOf<Pair<String, Rect>>()
        var visitedNodes = 0

        fun normalized(value: CharSequence?): String =
            value?.toString()?.lowercase()?.replace(Regex("\\s+"), " ")?.trim().orEmpty()

        fun collect(node: android.view.accessibility.AccessibilityNodeInfo, depth: Int) {
            if (depth > 22 || visitedNodes >= 500) return
            visitedNodes++

            val text = normalized(node.text)
            val description = normalized(node.contentDescription)
            val resourceId = normalized(node.viewIdResourceName)
            val searchable = listOf(text, description, resourceId).filter { it.isNotBlank() }

            if (searchable.any { value ->
                    if (platform == "reels") {
                        value == "reels" || value == "reel" ||
                            value.contains("/reels") || value.contains(":id/reels")
                    } else {
                        value == "shorts" || value == "short" ||
                            value.contains("/shorts") || value.contains(":id/shorts")
                    }
                }
            ) {
                markerFound = true
            }

            val action = when {
                searchable.any { Regex("\\blike(?:d)?\\b").containsMatchIn(it) } -> "like"
                searchable.any { Regex("\\bcomments?\\b").containsMatchIn(it) } -> "comment"
                searchable.any { Regex("\\bshare\\b").containsMatchIn(it) } -> "share"
                searchable.any { Regex("\\b(dislike|not interested)\\b").containsMatchIn(it) } -> "dislike"
                searchable.any { Regex("\\b(audio|original audio|sound)\\b").containsMatchIn(it) } -> "audio"
                searchable.any { Regex("\\b(remix|subscribe|save)\\b").containsMatchIn(it) } -> "other"
                else -> null
            }

            if (action != null && (node.isClickable || description.isNotBlank())) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                val centerX = bounds.centerX()
                val centerY = bounds.centerY()
                // The short-video interaction rail is positioned on the right.
                if (!bounds.isEmpty && centerX >= screenWidth * 0.62f &&
                    centerY in (screenHeight * 0.12f)..(screenHeight * 0.92f)
                ) {
                    actionControls.add(action to bounds)
                }
            }

            for (index in 0 until node.childCount) {
                if (visitedNodes >= 500) break
                val child = node.getChild(index) ?: continue
                try {
                    collect(child, depth + 1)
                } finally {
                    child.recycle()
                }
            }
        }

        try {
            collect(root, 0)
        } finally {
            root.recycle()
        }

        if (!markerFound) return false

        // Require two different action types at clearly separated vertical
        // positions. A single navigation tab or isolated button cannot qualify.
        val distinctActions = actionControls.distinctBy { it.first }
        val hasVerticalRail = distinctActions.size >= 2 && distinctActions.any { first ->
            distinctActions.any { second ->
                first.first != second.first &&
                    kotlin.math.abs(first.second.centerY() - second.second.centerY()) >= screenHeight * 0.07f
            }
        }
        if (!hasVerticalRail) return false

        if (!shortFormChecksInFlight.add(platform)) return false
        serviceScope.launch {
            try {
                val enabled = runCatching {
                    if (platform == "reels") {
                        reelsBlocker.shouldBlock(packageName)
                    } else {
                        shortsBlocker.shouldBlock(packageName)
                    }
                }.getOrDefault(false)

                if (!enabled) return@launch

                val now = SystemClock.elapsedRealtime()
                val cooldownKey = "shortform:$platform:$packageName"
                val previous = lastBlockedAt[cooldownKey]
                if (previous != null && now - previous < BLOCK_COOLDOWN_MS) return@launch

                lastBlockedAt[cooldownKey] = now
                lastBlockedAt.entries.removeAll { now - it.value > COOLDOWN_RETENTION_MS }
                AppBlockingDiagnostics.record(
                    "Short-form feed blocked; type=$platform; package=$packageName; evidence=marker+right-side-action-rail"
                )
                val result = runCatching { performGlobalAction(GLOBAL_ACTION_HOME) }
                AppBlockingDiagnostics.record(
                    "Short-form block action; type=$platform; package=$packageName; success=${result.getOrNull() == true}; error=${result.exceptionOrNull()?.message}"
                )
            } finally {
                shortFormChecksInFlight.remove(platform)
            }
        }
        return false
    }

    private suspend fun evaluateForegroundPackage(packageName: String) {
        // Refresh from DataStore on each foreground transition so an expired
        // timed rule cannot remain active merely because the service cached it.
        val blockedSnapshot = runCatching { getBlockedApps() }.getOrElse { error ->
            AppBlockingDiagnostics.record(
                "Decision=deferred; package=$packageName; reason=blocklist read failed: ${error.message}"
            )
            return
        }.also {
            blockedPackages = it
            blocklistLoaded = true
        }

        val limitReached = runCatching {
            appLimitEnforcer.hasReachedLimit(packageName)
        }.getOrElse { error ->
            AppBlockingDiagnostics.record(
                "App limit check failed; package=$packageName; error=${error.message}"
            )
            false
        }

        if (packageName !in blockedSnapshot && !limitReached) {
            if (lastEnforcedPackage != null) {
                AppBlockingDiagnostics.record("Enforcement state reset; foreground package=$packageName")
            }
            lastEnforcedPackage = null
            AppBlockingDiagnostics.record("Decision=allow; package=$packageName; reason=no active block rule")
            return
        }

        val reason = if (limitReached) "daily time limit reached" else "package is in blocklist"
        if (lastEnforcedPackage == packageName) {
            AppBlockingDiagnostics.record("Decision=already enforced; package=$packageName; reason=$reason")
            return
        }
        enforceBlock(packageName, reason)
    }

    private fun enforceBlock(packageName: String, reason: String) {
        if (lastEnforcedPackage == packageName) return
        AppBlockingDiagnostics.record("Decision=blocked; package=$packageName; reason=$reason")

        // Keep a single blocking surface. Competing HOME, overlay, and Activity
        // transitions can race and cause visible flicker.
        AppBlockingDiagnostics.record("Action attempt=blocking activity; package=$packageName")
        val result = runCatching {
            startActivity(
                Intent(this, BlockedAppActivity::class.java)
                    .putExtra(BlockedAppActivity.EXTRA_PACKAGE_NAME, packageName)
                    .addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
            )
            true
        }
        val launched = result.getOrNull() == true
        if (launched) lastEnforcedPackage = packageName
        else AppBlockingDiagnostics.record("Enforcement launch failed; package=$packageName; retry allowed")
        AppBlockingDiagnostics.record(
            "Action result=blocking activity; package=$packageName; success=$launched; error=${result.exceptionOrNull()?.message}"
        )
    }

    private fun ignoredPackageReason(packageName: String): String? {
        if (packageName == applicationContext.packageName) return "own app"
        if (packageName == "com.android.systemui") return "Android System UI"
        if (packageName == defaultLauncherPackage) return "default launcher"
        if (packageName in inputMethodPackages) return "enabled input method"
        if (packageName.contains("inputmethod", ignoreCase = true) ||
            packageName.contains("keyboard", ignoreCase = true) ||
            packageName.startsWith("com.google.android.inputmethod") ||
            packageName.startsWith("com.samsung.android.honeyboard") ||
            packageName.startsWith("com.swiftkey")
        ) return "keyboard/input method"
        return null
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        foregroundPackageEvents.close()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val BLOCK_COOLDOWN_MS = 1_500L
        private const val COOLDOWN_RETENTION_MS = 60_000L
    }
}
