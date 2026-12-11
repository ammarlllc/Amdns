package com.example.core

object AntiSpamFilter {
    private val linkOrHandlePattern = Regex(
        pattern = "(?i)(https?://|www\\.|t\\.me/|wa\\.me/|instagram\\.com|facebook\\.com|tiktok\\.com|snapchat\\.com|discord\\.gg|\\b[a-z0-9-]+\\.(com|net|org|io|pk|co|xyz|me|info)\\b|@[a-zA-Z0-9_]{2,})",
    )

    private val contactSpamPattern = Regex(
        pattern = "(?i)(\\b(whatsapp|telegram|insta|snap|wechat|skype)\\b.*\\d{4,}|\\+?\\d[\\d\\s\\-]{8,}\\d)"
    )

    fun containsBlockedContent(text: String): Boolean {
        val trimmed = text.trim()
        return linkOrHandlePattern.containsMatchIn(trimmed) ||
            contactSpamPattern.containsMatchIn(trimmed)
    }

    fun validationError(text: String): String? {
        if (text.isBlank()) return "Message cannot be empty."
        if (containsBlockedContent(text)) {
            return "Blocked: URLs, website links, social handles (@), and external contact info are not allowed."
        }
        return null
    }
}
