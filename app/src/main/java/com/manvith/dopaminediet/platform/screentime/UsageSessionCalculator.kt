package com.manvith.dopaminediet.platform.screentime

import android.app.usage.UsageEvents

/**
 * Reconstructs foreground sessions from Android usage events.
 *
 * Events before the requested interval are used to establish whether an app
 * was already foreground when the interval began. Every contribution is
 * clipped to the requested [startTimeMillis, endTimeMillis] window.
 */
internal class UsageSessionCalculator {

    fun calculate(
        events: UsageEvents,
        startTimeMillis: Long,
        endTimeMillis: Long
    ): Map<String, Long> {
        if (endTimeMillis <= startTimeMillis) return emptyMap()

        val activeSince = mutableMapOf<String, Long>()
        val totals = mutableMapOf<String, Long>()
        val event = UsageEvents.Event()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val packageName = event.packageName?.takeIf { it.isNotBlank() } ?: continue
            val timestamp = event.timeStamp.coerceIn(startTimeMillis, endTimeMillis)

            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND,
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    // Multiple resume notifications must not start duplicate sessions.
                    activeSince.putIfAbsent(packageName, timestamp)
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND,
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val sessionStart = activeSince.remove(packageName) ?: continue
                    val duration = timestamp - sessionStart
                    if (duration > 0L) {
                        totals[packageName] = (totals[packageName] ?: 0L) + duration
                    }
                }
            }
        }

        // Apps still foreground at query end are counted only up to that boundary.
        activeSince.forEach { (packageName, sessionStart) ->
            val duration = endTimeMillis - sessionStart
            if (duration > 0L) {
                totals[packageName] = (totals[packageName] ?: 0L) + duration
            }
        }

        return totals.filterValues { it > 0L }
    }
}
