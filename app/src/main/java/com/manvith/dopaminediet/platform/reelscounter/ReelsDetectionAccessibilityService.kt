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

    // Keep independent throttling state for each supported app. A single global
    // throttle incorrectly couples Instagram, YouTube and Facebook activity.
    private val lastRecordedAtByPlatform = mutableMapOf<ReelPlatform, Long>()
    private val lastEventTimeByPlatform = mutableMapOf<ReelPlatform, Long>()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        val packageName = event.packageName?.toString() ?: return
        val platform = ReelPlatform.fromPackageName(packageName) ?: return

        val eventTime = event.eventTime
        val previousEventTime = lastEventTimeByPlatform[platform]
        // Android can dispatch the same event more than once. Drop exact repeats.
        if (previousEventTime == eventTime) return

        val now = SystemClock.elapsedRealtime()
        val previousRecordedAt = lastRecordedAtByPlatform[platform] ?: 0L
        if (now - previousRecordedAt < MIN_RECORD_INTERVAL_MS) {
            lastEventTimeByPlatform[platform] = eventTime
            return
        }

        lastEventTimeByPlatform[platform] = eventTime
        lastRecordedAtByPlatform[platform] = now

        serviceScope.launch {
            runCatching { repository.recordInteraction(platform) }
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        serviceScope.cancel()
        lastRecordedAtByPlatform.clear()
        lastEventTimeByPlatform.clear()
        super.onDestroy()
    }

    private companion object {
        // Limits duplicate accessibility callbacks while allowing normal feed use
        // to register more than one interaction during a longer session.
        const val MIN_RECORD_INTERVAL_MS = 900L
    }
}
