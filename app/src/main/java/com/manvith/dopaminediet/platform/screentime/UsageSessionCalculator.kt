package com.manvith.dopaminediet.platform.screentime

import android.app.usage.UsageEvents

/**
 * Reconstructs per-package foreground sessions from Android usage events.
 *
 * Android exposes two generations of foreground events:
 * - ACTIVITY_RESUMED / ACTIVITY_PAUSED / ACTIVITY_STOPPED
 * - MOVE_TO_FOREGROUND / MOVE_TO_BACKGROUND
 *
 * They describe the same lifecycle at different API levels. Processing both
 * families together can create duplicate or unmatched transitions, so this
 * calculator selects the activity-level family whenever it is present.
 */
internal class UsageSessionCalculator {

    fun calculate(
        events: UsageEvents,
        startTimeMillis: Long,
        endTimeMillis: Long
    ): Map<String, Long> {
        if (endTimeMillis <= startTimeMillis) return emptyMap()

        val collectedEvents = mutableListOf<RecordedEvent>()
        val event = UsageEvents.Event()
        var hasActivityLifecycleEvents = false

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val packageName = event.packageName?.takeIf { it.isNotBlank() } ?: continue
            val type = event.eventType

            if (type == UsageEvents.Event.ACTIVITY_RESUMED ||
                type == UsageEvents.Event.ACTIVITY_PAUSED ||
                type == UsageEvents.Event.ACTIVITY_STOPPED
            ) {
                hasActivityLifecycleEvents = true
            }

            collectedEvents += RecordedEvent(
                packageName = packageName,
                className = event.className?.takeIf { it.isNotBlank() },
                timestamp = event.timeStamp,
                type = type
            )
        }

        val activeActivities = mutableMapOf<String, MutableSet<String>>()
        val activeSince = mutableMapOf<String, Long>()
        val totals = mutableMapOf<String, Long>()

        fun closePackage(packageName: String, timestamp: Long) {
            val sessionStart = activeSince.remove(packageName) ?: return
            val clippedEnd = timestamp.coerceIn(startTimeMillis, endTimeMillis)
            val duration = clippedEnd - sessionStart
            if (duration > 0L) {
                totals[packageName] = (totals[packageName] ?: 0L) + duration
            }
            activeActivities.remove(packageName)
        }

        for (record in collectedEvents) {
            // Keep pre-interval transitions to establish which apps were already
            // foreground at startTimeMillis, but never count time before start.
            if (record.timestamp > endTimeMillis) continue
            val timestamp = record.timestamp.coerceIn(startTimeMillis, endTimeMillis)

            if (hasActivityLifecycleEvents) {
                val activity = record.className ?: PACKAGE_ACTIVITY
                when (record.type) {
                    UsageEvents.Event.ACTIVITY_RESUMED -> {
                        val activities = activeActivities.getOrPut(record.packageName) {
                            mutableSetOf()
                        }
                        if (activities.add(activity) &&
                            record.packageName !in activeSince
                        ) {
                            activeSince[record.packageName] = timestamp
                        }
                    }

                    UsageEvents.Event.ACTIVITY_PAUSED,
                    UsageEvents.Event.ACTIVITY_STOPPED -> {
                        val activities = activeActivities[record.packageName]
                        activities?.remove(activity)
                        if (activities.isNullOrEmpty()) {
                            closePackage(record.packageName, timestamp)
                        }
                    }
                }
            } else {
                when (record.type) {
                    UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                        if (record.packageName !in activeSince) {
                            activeSince[record.packageName] = timestamp
                        }
                    }

                    UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                        closePackage(record.packageName, timestamp)
                    }
                }
            }
        }

        activeSince.keys.toList().forEach { packageName ->
            closePackage(packageName, endTimeMillis)
        }

        return totals.filterValues { it > 0L }
    }

    private data class RecordedEvent(
        val packageName: String,
        val className: String?,
        val timestamp: Long,
        val type: Int
    )

    private companion object {
        const val PACKAGE_ACTIVITY = "__package_activity__"
    }
}
