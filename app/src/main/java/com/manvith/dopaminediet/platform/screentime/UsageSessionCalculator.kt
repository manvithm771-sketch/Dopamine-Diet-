package com.manvith.dopaminediet.platform.screentime

import android.app.usage.UsageEvents

/**
 * Calculates per-app foreground duration from Android usage events.
 *
 * The caller supplies events for the requested time window and the window's
 * end time. Any session still active at the end of the event stream is closed
 * at [endTimeMillis].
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

            val packageName = event.packageName ?: continue
            val timestamp = event.timeStamp.coerceIn(startTimeMillis, endTimeMillis)

            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND,
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    // Ignore duplicate foreground notifications for the same app.
                    activeSince.putIfAbsent(packageName, timestamp)
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND,
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val foregroundStart = activeSince.remove(packageName)
                    if (foregroundStart != null && timestamp > foregroundStart) {
                        totals[packageName] = (totals[packageName] ?: 0L) +
                            (timestamp - foregroundStart)
                    }
                }
            }
        }

        // Include sessions that remain active at the end of the requested window.
        activeSince.forEach { (packageName, foregroundStart) ->
            if (endTimeMillis > foregroundStart) {
                totals[packageName] = (totals[packageName] ?: 0L) +
                    (endTimeMillis - foregroundStart)
            }
        }

        return totals.filterValues { it > 0L }
    }
}
