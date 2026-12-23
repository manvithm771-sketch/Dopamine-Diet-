package com.manvith.dopaminediet.platform.shortform

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Conservative YouTube Shorts screen classifier.
 *
 * It does not read node text, captions, usernames, comments or descriptions containing
 * arbitrary content. It uses resource identifiers plus a small allow-list of standard
 * accessibility action labels, and requires a vertically arranged right-side action rail.
 */
internal object ShortsScreenClassifier {
    private const val MAX_DEPTH = 22
    private const val MAX_NODES = 500

    fun isShortsViewer(root: AccessibilityNodeInfo?): Boolean {
        root ?: return false
        val metrics = rootBounds(root)
        if (metrics.isEmpty) {
            root.recycle()
            return false
        }

        var visited = 0
        var shortsMarker = false
        val actionCenters = mutableListOf<Pair<String, Int>>()

        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            if (depth > MAX_DEPTH || visited >= MAX_NODES) return
            visited++

            val resourceId = node.viewIdResourceName.orEmpty().lowercase()
            val description = node.contentDescription?.toString()?.trim()?.lowercase().orEmpty()

            if (resourceId.contains("shorts") ||
                resourceId.contains("reel_recycler") ||
                description == "shorts"
            ) {
                shortsMarker = true
            }

            val action = when {
                description == "like" || description.startsWith("like ") -> "like"
                description == "comment" || description.startsWith("comment ") -> "comment"
                description == "share" || description.startsWith("share ") -> "share"
                else -> null
            }
            if (action != null) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (!bounds.isEmpty && bounds.centerX() >= metrics.width() * 0.62f &&
                    bounds.centerY() in (metrics.height() * 0.12f).toInt()..(metrics.height() * 0.92f).toInt()
                ) {
                    actionCenters += action to bounds.centerY()
                }
            }

            for (index in 0 until node.childCount) {
                if (visited >= MAX_NODES) break
                val child = node.getChild(index) ?: continue
                try {
                    visit(child, depth + 1)
                } finally {
                    child.recycle()
                }
            }
        }

        return try {
            visit(root, 0)
            if (!shortsMarker) return false
            val distinct = actionCenters.distinctBy { it.first }
            distinct.size >= 2 && distinct.any { first ->
                distinct.any { second ->
                    first.first != second.first &&
                        kotlin.math.abs(first.second - second.second) >= metrics.height() * 0.07f
                }
            }
        } finally {
            root.recycle()
        }
    }

    private fun rootBounds(root: AccessibilityNodeInfo): Rect =
        Rect().also(root::getBoundsInScreen)
}
