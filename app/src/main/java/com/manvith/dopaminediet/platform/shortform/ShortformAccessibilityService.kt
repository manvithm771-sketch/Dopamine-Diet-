package com.manvith.dopaminediet.platform.shortform

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform
import com.manvith.dopaminediet.domain.shortform.repository.ReelsCounterRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Detects Instagram Reels and YouTube Shorts independently.
 *
 * Instagram counts settled pager positions. YouTube Shorts is evaluated on
 * window/content/scroll events so entering the viewer does not depend on a
 * scroll callback being the first event delivered. A count is recorded only
 * for a real TYPE_VIEW_SCROLLED event while the Shorts hierarchy is present.
 */
@AndroidEntryPoint
class ShortformAccessibilityService : AccessibilityService() {

    @Inject lateinit var repository: ReelsCounterRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val detector = ShortformDetector(MIN_SHORTS_INTERVAL_MS)
    private var lastPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        detector.reset()
        lastPackage = null
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val packageName = event.packageName?.toString() ?: return
        val now = SystemClock.elapsedRealtime()

        if (packageName != lastPackage) {
            detector.reset()
            lastPackage = packageName
        }

        when (packageName) {
            INSTAGRAM_PACKAGE -> {
                if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return
                val source = event.source ?: return
                val isReelsPager = try {
                    source.viewIdResourceName == INSTAGRAM_REELS_PAGER_ID
                } finally {
                    source.recycle()
                }
                if (!isReelsPager) return
                if (!detector.shouldRecordInstagram(
                        fromIndex = event.fromIndex,
                        toIndex = event.toIndex,
                        itemCount = event.itemCount
                    )
                ) return
                record(ReelPlatform.INSTAGRAM)
            }

            YOUTUBE_PACKAGE -> {
                if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED &&
                    event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                    event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED &&
                    event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                ) return

                // Window events help recognize the viewer on entry; they never count.
                if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) {
                    ShortsScreenClassifier.isShortsViewer(rootInActiveWindow, event.source)
                    return
                }

                if (!ShortsScreenClassifier.isShortsViewer(rootInActiveWindow)) return
                if (!detector.shouldRecordShorts(event.eventTime, now)) return
                record(ReelPlatform.YOUTUBE)
            }

            else -> Unit
        }
    }

    private fun record(platform: ReelPlatform) {
        serviceScope.launch {
            runCatching { repository.recordInteraction(platform) }
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        detector.reset()
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val INSTAGRAM_PACKAGE = "com.instagram.android"
        const val YOUTUBE_PACKAGE = "com.google.android.youtube"
        const val INSTAGRAM_REELS_PAGER_ID =
            "com.instagram.android:id/clips_viewer_view_pager"
        const val MIN_SHORTS_INTERVAL_MS = 900L
    }
}
