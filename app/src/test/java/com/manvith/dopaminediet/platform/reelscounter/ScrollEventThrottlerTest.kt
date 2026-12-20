package com.manvith.dopaminediet.platform.reelscounter

import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrollEventThrottlerTest {

    @Test
    fun firstEventForEachPlatformIsRecordedIndependently() {
        val throttler = ScrollEventThrottler(900L)
        assertTrue(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 100L, 1_000L))
        assertTrue(throttler.shouldRecord(ReelPlatform.YOUTUBE, 100L, 1_000L))
    }

    @Test
    fun duplicateAccessibilityEventIsIgnored() {
        val throttler = ScrollEventThrottler(900L)
        assertTrue(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 100L, 1_000L))
        assertFalse(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 100L, 2_000L))
    }

    @Test
    fun eventsInsideThrottleWindowAreIgnored() {
        val throttler = ScrollEventThrottler(900L)
        assertTrue(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 100L, 1_000L))
        assertFalse(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 200L, 1_899L))
    }

    @Test
    fun eventAfterThrottleWindowIsRecorded() {
        val throttler = ScrollEventThrottler(900L)
        assertTrue(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 100L, 1_000L))
        assertTrue(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 200L, 1_900L))
    }

    @Test
    fun resetAllowsNewEventSequence() {
        val throttler = ScrollEventThrottler(900L)
        assertTrue(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 100L, 1_000L))
        throttler.reset()
        assertTrue(throttler.shouldRecord(ReelPlatform.INSTAGRAM, 100L, 1_001L))
    }
}
