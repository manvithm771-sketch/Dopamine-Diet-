package com.manvith.dopaminediet.platform.shortform

/**
 * Tracks distinct, settled short-form feed positions. Instagram exposes pager indices,
 * so its strategy can reject unfinished swipes and revisited positions. YouTube Shorts
 * currently uses a separately gated interaction strategy because its accessibility
 * pager indices are not established by the checked-in project evidence.
 */
internal class ShortformDetector(
    private val minimumShortsIntervalMillis: Long
) {
    private val instagramSeen = HashSet<Int>()
    private var instagramEpoch = 0
    private var lastInstagramIndex = -1
    private var lastInstagramItemCount = -1

    private var lastShortsEventTime = Long.MIN_VALUE
    private var lastShortsRecordedAt = Long.MIN_VALUE

    fun shouldRecordInstagram(
        fromIndex: Int,
        toIndex: Int,
        itemCount: Int,
    ): Boolean {
        if (toIndex < 0 || itemCount < 0) return false
        if (fromIndex >= 0 && fromIndex != toIndex) return false

        // A feed refresh is only inferred when the item count shrinks AND the
        // visible index moves backwards. Either signal alone is ambiguous.
        if (lastInstagramItemCount >= 0 &&
            itemCount < lastInstagramItemCount &&
            lastInstagramIndex >= 0 &&
            toIndex < lastInstagramIndex
        ) {
            instagramEpoch++
            instagramSeen.clear()
        }

        lastInstagramItemCount = itemCount
        lastInstagramIndex = toIndex
        return instagramSeen.add(toIndex)
    }

    /**
     * YouTube Shorts is counted only after the service independently confirms the
     * Shorts viewer. Accessibility does not consistently expose stable page indices,
     * so this remains an interaction estimate, not a verified video-view count.
     */
    fun shouldRecordShorts(eventTime: Long, elapsedRealtime: Long): Boolean {
        if (eventTime == lastShortsEventTime) return false
        lastShortsEventTime = eventTime

        if (lastShortsRecordedAt != Long.MIN_VALUE &&
            elapsedRealtime - lastShortsRecordedAt < minimumShortsIntervalMillis
        ) return false

        lastShortsRecordedAt = elapsedRealtime
        return true
    }

    fun reset() {
        instagramSeen.clear()
        instagramEpoch = 0
        lastInstagramIndex = -1
        lastInstagramItemCount = -1
        lastShortsEventTime = Long.MIN_VALUE
        lastShortsRecordedAt = Long.MIN_VALUE
    }
}
