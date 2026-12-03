package com.mindful.android.services.accessibility

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityNodeInfo
import kotlin.math.max
import kotlin.math.min

/**
 * Covers only the Instagram Stories tray when its accessible row can be identified.
 * It deliberately does not target Reels or Search navigation nodes.
 */
internal class InstagramStoriesOverlay(private val context: Context) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlay: View? = null
    private var lastBounds: Rect? = null

    fun update(root: AccessibilityNodeInfo?) {
        if (root == null || root.packageName?.toString() != INSTAGRAM_PACKAGE) {
            hide()
            return
        }

        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(metrics)
        val screenWidth = metrics.widthPixels
        val screenHeight = metrics.heightPixels
        val density = metrics.density
        val storyNodes = mutableListOf<AccessibilityNodeInfo>()
        collectStoryNodes(root, storyNodes, 0)

        var best: Rect? = null
        var bestArea = Int.MAX_VALUE
        for (storyNode in storyNodes) {
            var ancestor: AccessibilityNodeInfo? = storyNode
            repeat(6) {
                val current = ancestor ?: return@repeat
                val bounds = Rect().also(current::getBoundsInScreen)
                val width = bounds.width()
                val height = bounds.height()
                val valid = width >= screenWidth * 0.72f &&
                    height in (48 * density).toInt()..(240 * density).toInt() &&
                    bounds.top >= 0 && bounds.top < screenHeight * 0.48f &&
                    bounds.bottom <= screenHeight * 0.55f
                if (valid) {
                    val area = width * height
                    if (area < bestArea) {
                        bestArea = area
                        best = bounds
                    }
                }
                ancestor = current.parent
            }
        }

        val target = best
        if (target == null) {
            hide()
            return
        }
        show(target, density)
    }

    private fun collectStoryNodes(
        node: AccessibilityNodeInfo,
        result: MutableList<AccessibilityNodeInfo>,
        depth: Int
    ) {
        if (depth > 18) return
        val id = node.viewIdResourceName.orEmpty().lowercase()
        val text = node.text?.toString().orEmpty().lowercase()
        val description = node.contentDescription?.toString().orEmpty().lowercase()
        val storyMarker = id.contains("story") ||
            text.contains("your story") ||
            text.contains("add to story") ||
            description.contains("story")
        if (storyMarker) result.add(node)

        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            collectStoryNodes(child, result, depth + 1)
        }
    }

    private fun show(bounds: Rect, density: Float) {
        val left = max(0, bounds.left)
        val top = max(0, bounds.top)
        val width = min(bounds.width(), context.resources.displayMetrics.widthPixels - left)
        val height = bounds.height()
        if (width <= 0 || height <= 0) return
        if (lastBounds == bounds && overlay != null) return

        hide()
        val nightMode = context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val cover = View(context).apply {
            setBackgroundColor(if (nightMode) Color.rgb(18, 18, 18) else Color.WHITE)
            setOnTouchListener { _, _ -> true }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val params = WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.OPAQUE
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = left
            y = top
        }
        runCatching {
            windowManager.addView(cover, params)
            overlay = cover
            lastBounds = Rect(bounds)
            Log.d(TAG, "Covered Instagram Stories tray at $bounds")
        }.onFailure {
            Log.w(TAG, "Unable to cover Instagram Stories tray", it)
        }
    }

    fun hide() {
        val current = overlay ?: return
        runCatching { windowManager.removeView(current) }
        overlay = null
        lastBounds = null
    }

    companion object {
        private const val TAG = "Mindful.InstagramStories"
        private const val INSTAGRAM_PACKAGE = "com.instagram.android"
    }
}
