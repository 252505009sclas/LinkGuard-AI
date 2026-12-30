package com.example.linkguard.utils

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

object UrlUtils {

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('.', ',', ';', ')', ']', '>', '"', '\'')
        if (trimmed.isBlank()) return ""
        return when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("hxxp://", ignoreCase = true) -> "http://${trimmed.substring(7)}"
            trimmed.startsWith("hxxps://", ignoreCase = true) -> "https://${trimmed.substring(8)}"
            else -> "https://$trimmed"
        }
    }

    fun extractHost(rawUrl: String): String {
        val normalized = normalizeUrl(rawUrl)
        return try {
            val uri = URI(normalized)
            (uri.host ?: normalized.substringAfter("://").substringBefore("/").substringBefore("?"))
                .lowercase(Locale.ROOT)
                .removePrefix("www.")
        } catch (_: Exception) {
            normalized
                .substringAfter("://")
                .substringBefore("/")
                .substringBefore("?")
                .substringBefore(":")
                .substringAfter("@")
                .lowercase(Locale.ROOT)
                .removePrefix("www.")
        }
    }

    fun defangUrl(url: String): String {
        return url
            .replace("https://", "hxxps://", ignoreCase = true)
            .replace("http://", "hxxp://", ignoreCase = true)
            .replace(".", "[.]")
    }

    fun encodeForRoute(value: String): String {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
    }

    fun decodeFromRoute(encoded: String): String {
        return try {
            URLDecoder.decode(encoded, StandardCharsets.UTF_8.name())
        } catch (_: Exception) {
            encoded
        }
    }

    fun hasValidSchemeAndHost(raw: String): Boolean {
        val normalized = normalizeUrl(raw)
        val host = extractHost(normalized)
        return host.contains(".") && host.length >= 4 && !host.contains(" ")
    }
}
