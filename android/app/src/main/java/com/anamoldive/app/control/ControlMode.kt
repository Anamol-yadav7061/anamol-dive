package com.anamoldive.app.control

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

/** How the agent controls the device. */
enum class ControlMode(val label: String) {
    ACCESSIBILITY("Accessibility"),
    SHIZUKU("Shizuku (ADB)"),
    DEMO("Demo (simulated)")
}

data class ControlStatus(
    val mode: ControlMode,
    val available: Boolean,
    val detail: String
)

/**
 * Picks the best available control mode and reports per-mode availability.
 * Priority when auto-selecting: Shizuku > Accessibility > Demo.
 */
class ControlManager(private val context: Context) {

    fun availability(mode: ControlMode): ControlStatus = when (mode) {
        ControlMode.ACCESSIBILITY -> ControlStatus(mode, isAccessibilityEnabled(), if (isAccessibilityEnabled()) "Service enabled" else "Enable Anamol Dive in Accessibility settings")
        ControlMode.SHIZUKU -> ControlStatus(mode, isShizukuReady(), if (isShizukuReady()) "Shizuku permission granted" else "Start Shizuku and grant permission")
        ControlMode.DEMO -> ControlStatus(mode, true, "Always available (no device control)")
    }

    fun bestAvailable(): ControlMode = when {
        isShizukuReady() -> ControlMode.SHIZUKU
        isAccessibilityEnabled() -> ControlMode.ACCESSIBILITY
        else -> ControlMode.DEMO
    }

    fun isAccessibilityEnabled(): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return false
        val enabled = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        val expected = "${context.packageName}/.control.AnamolAccessibilityService"
        val flat = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        return enabled.any { it.id == expected } || flat.contains(context.packageName)
    }

    fun isShizukuReady(): Boolean {
        return try {
            val cls = Class.forName("rikka.shizuku.Shizuku")
            val ping = cls.getMethod("pingBinder").invoke(null) as Boolean
            val perm = cls.getMethod("checkSelfPermission").invoke(null) as Int
            ping && perm == 0 /* PackageManager.PERMISSION_GRANTED */
        } catch (_: Throwable) {
            false
        }
    }
}
