package com.example.linkguard.domain.usecase

import com.example.linkguard.utils.UrlUtils
import javax.inject.Inject

class UrlExtractor @Inject constructor() {

    private val fullUrlRegex = Regex(
        pattern = """(?i)\b(?:https?://|hxxps?://|www\.)[^\s<>"{}|\\^`]+""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val bareDomainRegex = Regex(
        pattern = """(?i)\b(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+(?:com|org|net|io|co|in|app|gov|edu|info|biz|xyz|top|click|zip|tk|ml|ga|cf|gq|buzz|work|support|rest|shop|me|ly|gd|gy|gl|ai|online|site|link|club|live|vip|win|icu|cyou|cfd|sbs)(?:/[^\s<>"{}|\\^`]*)?""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    fun extractUrls(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        val results = LinkedHashSet<String>()
        fullUrlRegex.findAll(text).forEach { match ->
            val cleaned = cleanCandidate(match.value)
            if (cleaned.isNotEmpty() && UrlUtils.hasValidSchemeAndHost(cleaned)) {
                results.add(UrlUtils.normalizeUrl(cleaned))
            }
        }
        bareDomainRegex.findAll(text).forEach { match ->
            val cleaned = cleanCandidate(match.value)
            val normalized = UrlUtils.normalizeUrl(cleaned)
            val alreadyCaptured = results.any {
                it.contains(cleaned, ignoreCase = true)
            }
            if (!alreadyCaptured && cleaned.isNotEmpty() && UrlUtils.hasValidSchemeAndHost(normalized)) {
                results.add(normalized)
            }
        }
        return results.toList()
    }

    private fun cleanCandidate(raw: String): String {
        return raw.trim().trimEnd('.', ',', ';', ':', '!', '?', ')', ']', '}', '>', '"', '\'')
    }
}
