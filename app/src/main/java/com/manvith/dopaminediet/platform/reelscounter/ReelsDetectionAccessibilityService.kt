package com.manvith.dopaminediet.platform.reelscounter

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform
import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Estimates feed interactions from scroll events in supported apps.
 * Does not retrieve or store window text, labels, or video content.
 */
@AndroidEntryPoint
class ReelsDetectionAccessibilityService : AccessibilityService() {
    @Inject lateinit var repository: ReelsCounterRepository
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastRecordedAt = 0L
    private var lastPlatform: ReelPlatform? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return
        val platform = ReelPlatform.fromPackageName(event.packageName?.toString() ?: return) ?: return
        val now = SystemClock.elapsedRealtime()
        if (platform == lastPlatform && now - lastRecordedAt < 1_500L) return
        lastPlatform = platform
        lastRecordedAt = now
        serviceScope.launch { runCatching { repository.recordInteraction(platform) } }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
