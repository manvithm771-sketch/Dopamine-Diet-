package com.manvith.dopaminediet.platform.shortform

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Identifies the dedicated YouTube Shorts viewer from its accessibility hierarchy.
 *
 * Prefer YouTube's Shorts/Reel-specific container IDs. When those IDs are not
 * exported by a YouTube release, require a Shorts/Reel marker plus a vertical
 * stack of viewer actions. Ordinary watch pages expose like/comment/share too,
 * so those actions alone are deliberately insufficient.
 */
internal object ShortsScreenClassifier {
    private const val YOUTUBE_PACKAGE = "com.google.android.youtube"
    private const val MAX_DEPTH = 32
    private const val MAX_NODES = 1_200

    private val strongContainerTokens = listOf(
        "reel_recycler",
        "reel_player_page_container",
        "shorts_player",
        "shorts_reel_player",
        "shorts_container",
        "shorts_view_pager",
        "shorts_player_page_container"
    )

    private val shortFormResourceTokens = listOf(
        "shorts",
        "reel_recycler",
        "reel_player"
    )

    fun isShortsViewer(
        root: AccessibilityNodeInfo?,
        eventSource: AccessibilityNodeInfo? = null
    ): Boolean {
        if (isShortsViewerInNode(root)) return true
        // Some YouTube builds expose a useful scroll source while the active
        // window root is unavailable or incomplete. Inspect that event node too.
        return eventSource !== root && isShortsViewerInNode(eventSource)
    }

    private fun isShortsViewerInNode(root: AccessibilityNodeInfo?): Boolean {
        root ?: return false

        // rootInActiveWindow can briefly refer to a system/overlay window while
        // an AccessibilityEvent still carries YouTube as its event package.
        // Never classify a non-YouTube root as a Shorts viewer.
        if (root.packageName?.toString() != YOUTUBE_PACKAGE) {
            root.recycle()
            return false
        }

        val screen = Rect().also(root::getBoundsInScreen)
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
            if (shortFormResourceTokens.any(resourceId::contains) ||
                description == "shorts" ||
                description == "youtube shorts"
            ) {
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
                    screen.left + screen.width() * 0.56f
                val withinViewer = bounds.centerY() >=
                    screen.top + screen.height() * 0.08f &&
                    bounds.centerY() <= screen.bottom - screen.height() * 0.04f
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
            if (strongShortsContainer) return true
            if (!shortsMarker) return false

            val distinctActions = actionCenters.distinctBy { it.first }
            distinctActions.size >= 2 && distinctActions.any { first ->
                distinctActions.any { second ->
                    first.first != second.first &&
                        kotlin.math.abs(first.second - second.second) >= screen.height() * 0.055f
                }
            }
        } finally {
            root.recycle()
        }
    }
}
