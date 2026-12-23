package com.manvith.dopaminediet.platform.screentime

import android.app.usage.UsageEvents

/**
 * Reconstructs per-package foreground sessions from Android usage events.
 * Contributions are clipped to the requested interval.
 */
internal class UsageSessionCalculator {

    fun calculate(
        events: UsageEvents,
        startTimeMillis: Long,
        endTimeMillis: Long
    ): Map<String, Long> {
        if (endTimeMillis <= startTimeMillis) return emptyMap()

        val activeActivities = mutableMapOf<String, MutableSet<String>>()
        val activeSince = mutableMapOf<String, Long>()
        val totals = mutableMapOf<String, Long>()
        val event = UsageEvents.Event()

        fun closePackage(packageName: String, timestamp: Long) {
            val sessionStart = activeSince.remove(packageName) ?: return
            val duration = timestamp - sessionStart
            if (duration > 0L) {
                totals[packageName] = (totals[packageName] ?: 0L) + duration
            }
            activeActivities.remove(packageName)
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val packageName = event.packageName?.takeIf { it.isNotBlank() } ?: continue
            val timestamp = event.timeStamp.coerceIn(startTimeMillis, endTimeMillis)
            val activity = event.className?.takeIf { it.isNotBlank() } ?: PACKAGE_ACTIVITY

            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    if (packageName !in activeSince) {
                        activeSince[packageName] = timestamp
                    }
                    activeActivities.getOrPut(packageName) { mutableSetOf() }.add(activity)
                }

                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    if (packageName !in activeSince) {
                        activeSince[packageName] = timestamp
                    }
                    activeActivities.getOrPut(packageName) { mutableSetOf() }.add(activity)
                }

                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val activities = activeActivities[packageName]
                    activities?.remove(activity)
                    if (activities.isNullOrEmpty()) {
                        closePackage(packageName, timestamp)
                    }
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND -> closePackage(packageName, timestamp)
            }
        }

        activeSince.keys.toList().forEach { packageName ->
            closePackage(packageName, endTimeMillis)
        }

        return totals.filterValues { it > 0L }
    }

    private companion object {
        const val PACKAGE_ACTIVITY = "__package_activity__"
    }
}
