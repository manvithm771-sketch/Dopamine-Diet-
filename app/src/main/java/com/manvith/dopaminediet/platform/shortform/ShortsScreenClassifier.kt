package com.manvith.dopaminediet.platform.shortform

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Identifies YouTube's Shorts viewer without classifying ordinary watch pages.
 *
 * YouTube has changed the accessibility labels and view hierarchy between releases.
 * Prefer the dedicated Shorts player containers when exposed; otherwise require a
 * Shorts marker together with multiple vertically arranged viewer actions.
 */
internal object ShortsScreenClassifier {
    private const val MAX_DEPTH = 28
    private const val MAX_NODES = 900

    private val strongContainerTokens = listOf(
        "reel_recycler",
        "reel_player_page_container",
        "shorts_player",
        "shorts_reel_player"
    )

    fun isShortsViewer(root: AccessibilityNodeInfo?): Boolean {
        root ?: return false
        val screen = rootBounds(root)
        if (screen.isEmpty) {
            root.recycle()
            return false
        }

        var visited = 0
        var strongShortsContainer = false
        var shortsMarker = false
        val actionCenters = mutableListOf<Pair<String, Int>>()

        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            if (depth > MAX_DEPTH || visited >= MAX_NODES) return
            visited++

            val resourceId = node.viewIdResourceName.orEmpty().lowercase()
            val description = node.contentDescription
                ?.toString()
                ?.trim()
                ?.lowercase()
                .orEmpty()

            if (strongContainerTokens.any(resourceId::contains)) {
                strongShortsContainer = true
            }
            if (resourceId.contains("shorts") || description == "shorts") {
                shortsMarker = true
            }

            val action = when {
                description == "like" || description.startsWith("like ") -> "like"
                description == "dislike" || description.startsWith("dislike ") -> "dislike"
                description == "comment" || description.startsWith("comment ") ||
                    description == "comments" || description.startsWith("comments ") -> "comment"
                description == "share" || description.startsWith("share ") -> "share"
                description == "remix" || description.startsWith("remix ") -> "remix"
                else -> null
            }

            if (action != null) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                val rightSide = bounds.centerX() >=
                    screen.left + screen.width() * 0.58f
                val withinViewer = bounds.centerY() in
                    (screen.top + screen.height() * 0.10f).toInt()..
                    (screen.top + screen.height() * 0.94f).toInt()
                if (!bounds.isEmpty && rightSide && withinViewer) {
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

            // These IDs identify the dedicated Shorts player, not the general watch UI.
            if (strongShortsContainer) return true
            if (!shortsMarker) return false

            val distinctActions = actionCenters.distinctBy { it.first }
            distinctActions.size >= 2 && distinctActions.any { first ->
                distinctActions.any { second ->
                    first.first != second.first &&
                        kotlin.math.abs(first.second - second.second) >= screen.height() * 0.06f
                }
            }
        } finally {
            root.recycle()
        }
    }

    private fun rootBounds(root: AccessibilityNodeInfo): Rect =
        Rect().also(root::getBoundsInScreen)
}
