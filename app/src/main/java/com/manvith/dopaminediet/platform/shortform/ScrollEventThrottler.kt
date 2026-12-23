package com.manvith.dopaminediet.platform.shortform

import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform

/**
 * Filters duplicate accessibility scroll callbacks and throttles recordings
 * independently for each supported platform.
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
