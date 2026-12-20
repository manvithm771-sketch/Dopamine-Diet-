package com.manvith.dopaminediet.data.mapper

import androidx.datastore.preferences.core.Preferences
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.domain.reelscounter.model.ReelCountSummary
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform

/**
 * Converts persisted per-platform reel interaction counts into a domain summary.
 */
fun Preferences.toReelCountSummary(dateKey: String): ReelCountSummary =
    ReelCountSummary(
        dateKey = dateKey,
        counts = ReelPlatform.entries.associateWith { platform ->
            this[PreferencesKeys.reelCount(dateKey, platform)] ?: 0
        }
    )

 
fun Preferences.toDailyReelCount(dateKey: String): com.manvith.dopaminediet.domain.reelscounter.model.DailyReelCount =
    com.manvith.dopaminediet.domain.reelscounter.model.DailyReelCount(
        dateKey = dateKey,
        counts = ReelPlatform.entries.associateWith { platform ->
            this[PreferencesKeys.reelCount(dateKey, platform)] ?: 0
        }
    )
