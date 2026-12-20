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
 * Records a privacy-minimal estimate of short-form-feed scroll interactions.
 *
 * Accessibility scroll events do not prove that a Reel or Short was displayed.
 * This service therefore never labels an interaction as a verified video view.
 * It does not request or inspect the accessibility node tree.
 */
@AndroidEntryPoint
class ReelsDetectionAccessibilityService : AccessibilityService() {

    @Inject lateinit var repository: ReelsCounterRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val eventThrottler = ScrollEventThrottler(MIN_RECORD_INTERVAL_MS)

    override fun onServiceConnected() {
        super.onServiceConnected()
        eventThrottler.reset()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        val packageName = event.packageName?.toString() ?: return
        val platform = ReelPlatform.fromPackageName(packageName) ?: return
        val now = SystemClock.elapsedRealtime()

        if (!eventThrottler.shouldRecord(platform, event.eventTime, now)) return

        serviceScope.launch {
            runCatching { repository.recordInteraction(platform) }
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        eventThrottler.reset()
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        // Per-app throttling reduces duplicate callbacks without coupling apps.
        const val MIN_RECORD_INTERVAL_MS = 900L
    }
}
