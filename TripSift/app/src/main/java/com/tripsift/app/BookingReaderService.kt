package com.tripsift.app

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.content.Context

class BookingReaderService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        val parts = mutableListOf<String>()
        collectText(root, parts)
        val text = parts.joinToString(" | ")
        if (text.isNotBlank()) {
            val prefs = getSharedPreferences("tripsift", Context.MODE_PRIVATE)
            prefs.edit().putString("last_screen_text", text.take(5000)).apply()
            // MVP intentionally evaluates and displays information only.
            // It does not tap Accept or interact with the ride app.
        }
        root.recycle()
    }

    private fun collectText(node: AccessibilityNodeInfo, output: MutableList<String>) {
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let(output::add)
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let(output::add)
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                collectText(child, output)
                child.recycle()
            }
        }
    }

    override fun onInterrupt() = Unit
}
