package com.anamoldive.app.agent

/**
 * Detects sensitive actions that must require explicit user confirmation before execution.
 * Also provides masking helpers so secrets never leak into logs.
 */
class ConfirmationGuard {

    private val sensitiveKeywords = listOf(
        "pay", "payment", "upi", "checkout", "purchase", "buy", "order",
        "send money", "transfer", "bank", "card", "cvv", "otp",
        "delete", "erase", "remove", "uninstall", "format", "wipe",
        "password", "passcode", "pin", "secret",
        "install", "permission", "grant",
        "message", "sms", "whatsapp", "email send"
    )

    private val sensitivePackages = listOf(
        "com.google.android.apps.nbu.paisa.user", // GPay
        "com.phonepe.app",
        "net.one97.paytm",
        "com.whatsapp",
        "com.android.mms",
        "com.google.android.gm"
    )

    /** Returns a human-readable reason if the action is sensitive, else null. */
    fun reasonIfSensitive(action: AgentAction): String? {
        return when (action) {
            is AgentAction.Type -> reasonForText(action.text)
            is AgentAction.OpenApp -> if (sensitivePackages.any { action.packageName.contains(it, true) })
                "Opening a sensitive app (${action.packageName})" else null
            is AgentAction.Tap -> {
                val r = action.reason.lowercase()
                if (sensitiveKeywords.any { r.contains(it) }) "Sensitive action: ${action.reason}" else null
            }
            is AgentAction.AskUser -> null
            is AgentAction.Swipe -> null
            AgentAction.GoBack -> null
            AgentAction.Done -> null
        }
    }

    fun reasonForText(text: String): String? {
        val l = text.lowercase()
        return when {
            looksLikeOtp(text) -> "Possible OTP code entry"
            looksLikeCardNumber(text) -> "Possible card number entry"
            looksLikeUpi(text) -> "Possible UPI/payment identifier"
            sensitiveKeywords.any { l.contains(it) } -> "Sensitive text entry"
            else -> null
        }
    }

    fun isSensitiveText(text: String): Boolean = reasonForText(text) != null

    /** Mask secrets for logs/UI. */
    fun maskForLog(text: String): String {
        if (text.isBlank()) return text
        if (looksLikeOtp(text) || looksLikeCardNumber(text)) return "•".repeat(text.length.coerceAtMost(8))
        if (looksLikeUpi(text)) return maskMiddle(text)
        if (text.length <= 4) return "••••"
        return text.take(2) + "•".repeat((text.length - 4).coerceAtLeast(2)) + text.takeLast(2)
    }

    fun maskMiddle(value: String): String {
        if (value.length <= 4) return "••••"
        return value.take(2) + "•••" + value.takeLast(2)
    }

    private fun looksLikeOtp(text: String): Boolean {
        val digits = text.filter { it.isDigit() }
        return digits.length in 4..8 && digits.length == text.trim().length
    }

    private fun looksLikeCardNumber(text: String): Boolean {
        val digits = text.filter { it.isDigit() }
        return digits.length in 12..19
    }

    private fun looksLikeUpi(text: String): Boolean = text.contains("@") && text.length < 64 && !text.contains(" ")
}
