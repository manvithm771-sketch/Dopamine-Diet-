package com.manvith.dopaminediet.platform.reelscounter

import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform

/**
 * Suppresses duplicate accessibility callbacks and limits how frequently a
 * platform can increment its estimated interaction counter.
 */
internal class ScrollEventThrottler(
    private val minimumIntervalMillis: Long
) {
    private val lastEventTimeByPlatform = mutableMapOf<ReelPlatform, Long>()
    private val lastRecordedAtByPlatform = mutableMapOf<ReelPlatform, Long>()

    fun shouldRecord(platform: ReelPlatform, eventTime: Long, elapsedRealtime: Long): Boolean {
        val previousEventTime = lastEventTimeByPlatform[platform]
        if (previousEventTime == eventTime) return false

        lastEventTimeByPlatform[platform] = eventTime
        val previousRecordedAt = lastRecordedAtByPlatform[platform]
        if (previousRecordedAt != null &&
            elapsedRealtime - previousRecordedAt < minimumIntervalMillis
        ) return false

        lastRecordedAtByPlatform[platform] = elapsedRealtime
        return true
    }

    fun reset() {
        lastEventTimeByPlatform.clear()
        lastRecordedAtByPlatform.clear()
    }
}
