package com.anamoldive.app.control

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.anamoldive.app.agent.ScreenObservation
import com.anamoldive.app.agent.UiElement

/**
 * Accessibility-based device control. Reads the UI tree and performs gestures.
 * Security: nodes marked as password are masked and never read into observations.
 */
class AnamolAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events can be used to trigger OBSERVE; kept minimal for now.
    }

    override fun onInterrupt() {}

    /** Capture a redacted view of the current screen. Password fields are never exposed. */
    fun observe(): ScreenObservation {
        val root = rootInActiveWindow ?: return ScreenObservation(packageName = "", elements = emptyList(), summary = "No active window")
        val elements = mutableListOf<UiElement>()
        collect(root, elements, depth = 0)
        val pkg = root.packageName?.toString() ?: ""
        val summary = elements.take(30).joinToString(" | ") { it.label }
        root.recycle()
        return ScreenObservation(packageName = pkg, elements = elements, summary = summary)
    }

    private fun collect(node: AccessibilityNodeInfo, out: MutableList<UiElement>, depth: Int) {
        if (depth > 12) return
        val isPassword = node.isPassword
        val text = when {
            isPassword -> "[PROTECTED]"
            node.text != null -> node.text.toString()
            node.contentDescription != null -> node.contentDescription.toString()
            else -> ""
        }
        val cls = node.className?.toString() ?: ""
        val rect = android.graphics.Rect()
        node.getBoundsInScreen(rect)
        if (text.isNotBlank() || node.isClickable || node.isEditable) {
            out.add(
                UiElement(
                    label = text,
                    className = cls,
                    clickable = node.isClickable,
                    editable = node.isEditable,
                    isPassword = isPassword,
                    bounds = listOf(rect.left, rect.top, rect.right, rect.bottom)
                )
            )
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collect(child, out, depth + 1)
            child.recycle()
        }
    }

    fun performTap(x: Float, y: Float, callback: (Boolean) -> Unit = {}) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 100)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { callback(true) }
            override fun onCancelled(gestureDescription: GestureDescription?) { callback(false) }
        }, null)
    }

    fun performSwipe(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long = 300, callback: (Boolean) -> Unit = {}) {
        val path = Path().apply { moveTo(startX, startY); lineTo(endX, endY) }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { callback(true) }
            override fun onCancelled(gestureDescription: GestureDescription?) { callback(false) }
        }, null)
    }

    /**
     * Type text into the currently focused editable node. Never types into password fields
     * unless explicitly allowed by a higher-level confirmed action.
     */
    fun performType(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val target = findFocusedEditable(root)
        val ok = if (target != null && !target.isPassword) {
            val args = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
            target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        } else {
            false
        }
        target?.recycle()
        root.recycle()
        return ok
    }

    private fun findFocusedEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isEditable && node.isFocused) return AccessibilityNodeInfo.obtain(node)
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findFocusedEditable(child)
            if (found != null) { child.recycle(); return found }
            child.recycle()
        }
        return null
    }

    fun performBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)

    companion object {
        // Simple static reference so other components can reach the active service in demo builds.
        @Volatile var instance: AnamolAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }
}
