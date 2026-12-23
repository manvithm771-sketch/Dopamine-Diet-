package com.manvith.dopaminediet.platform.screentime

import android.app.usage.UsageEvents

/**
 * Reconstructs per-package foreground sessions from Android usage events.
 *
 * Activity lifecycle events are preferred when available. Older devices use
 * MOVE_TO_FOREGROUND / MOVE_TO_BACKGROUND. The two event families are never
 * combined because they can represent duplicate lifecycle transitions.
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
            val type = event.eventType

            if (type == UsageEvents.Event.ACTIVITY_RESUMED ||
                type == UsageEvents.Event.ACTIVITY_PAUSED ||
                type == UsageEvents.Event.ACTIVITY_STOPPED
            ) {
                hasActivityLifecycleEvents = true
            }

            collectedEvents += RecordedEvent(
                packageName = event.packageName?.takeIf { it.isNotBlank() },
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

        fun closeAllPackages(timestamp: Long) {
            activeSince.keys.toList().forEach { packageName ->
                closePackage(packageName, timestamp)
            }
        }

        for (record in collectedEvents) {
            if (record.timestamp > endTimeMillis) continue
            val timestamp = record.timestamp.coerceIn(startTimeMillis, endTimeMillis)

            // A locked or non-interactive device cannot accrue app foreground
            // time. These are global events and may not have a package name.
            if (record.type == UsageEvents.Event.SCREEN_NON_INTERACTIVE ||
                record.type == UsageEvents.Event.KEYGUARD_SHOWN ||
                record.type == UsageEvents.Event.DEVICE_SHUTDOWN
            ) {
                closeAllPackages(timestamp)
                continue
            }

            val packageName = record.packageName ?: continue

            if (hasActivityLifecycleEvents) {
                val activity = record.className ?: PACKAGE_ACTIVITY
                when (record.type) {
                    UsageEvents.Event.ACTIVITY_RESUMED -> {
                        val activities = activeActivities.getOrPut(packageName) {
                            mutableSetOf()
                        }
                        if (activities.add(activity) && packageName !in activeSince) {
                            activeSince[packageName] = timestamp
                        }
                    }

                    UsageEvents.Event.ACTIVITY_PAUSED,
                    UsageEvents.Event.ACTIVITY_STOPPED -> {
                        val activities = activeActivities[packageName]
                        activities?.remove(activity)
                        if (activities.isNullOrEmpty()) {
                            closePackage(packageName, timestamp)
                        }
                    }
                }
            } else {
                when (record.type) {
                    UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                        if (packageName !in activeSince) {
                            activeSince[packageName] = timestamp
                        }
                    }

                    UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                        closePackage(packageName, timestamp)
                    }
                }
            }
        }

        closeAllPackages(endTimeMillis)
        return totals.filterValues { it > 0L }
    }

    private data class RecordedEvent(
        val packageName: String?,
        val className: String?,
        val timestamp: Long,
        val type: Int
    )

    private companion object {
        const val PACKAGE_ACTIVITY = "__package_activity__"
    }
}
