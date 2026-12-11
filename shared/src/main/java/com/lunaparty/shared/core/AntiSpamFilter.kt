package com.lunaparty.shared.core

object AntiSpamFilter {
    private val urlRegex = Regex(
        pattern = "(https?://\\S+|www\\.\\S+|\\b[a-zA-Z0-9-]+\\.(com|net|org|io|co|pk|me|tv|gg|xyz|app|info|ly|link|shop|site)\\b(/\\S*)?)",
        options = setOf(RegexOption.IGNORE_CASE)
    )
    private val socialHandleRegex = Regex(
        pattern = "(^|\\s)(@[a-zA-Z0-9_.]{3,}|t\\.me/\\S+|wa\\.me/\\S+|instagram\\.com/\\S+|tiktok\\.com/\\S+|snapchat\\.com/\\S+|facebook\\.com/\\S+)",
        options = setOf(RegexOption.IGNORE_CASE)
    )
    private val externalContactKeywords = Regex(
        pattern = "\\b(whatsapp|telegram|snapchat|instagram|insta|wechat|imo|viber|discord)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    data class FilterResult(
        val allowed: Boolean,
        val reason: String? = null
    )

    fun validateMessage(text: String): FilterResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return FilterResult(false, "Message cannot be empty.")
        }
        if (urlRegex.containsMatchIn(trimmed)) {
            return FilterResult(false, "Links and website URLs are blocked for safety.")
        }
        if (socialHandleRegex.containsMatchIn(trimmed)) {
            return FilterResult(false, "Social handles (@username) and invite links are blocked.")
        }
        if (externalContactKeywords.containsMatchIn(trimmed)) {
            return FilterResult(false, "Sharing external messaging apps/contacts is not permitted.")
        }
        return FilterResult(true, null)
    }
}
