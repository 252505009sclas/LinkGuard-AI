package com.example.linkguard.domain.usecase

import com.example.linkguard.domain.model.RiskFactor
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.model.ThreatCategory
import com.example.linkguard.utils.UrlUtils
import java.net.URI
import java.util.Locale
import javax.inject.Inject
import kotlin.math.ln

/**
 * Deterministic, explainable multi-signal AI Security Engine.
 * Produces reproducible risk scores (0..100) with weighted factor attributions.
 */
class SecurityAnalysisEngine @Inject constructor() {

    private val trustedDomains = setOf(
        "google.com", "youtube.com", "github.com", "microsoft.com", "apple.com",
        "amazon.com", "amazon.in", "paypal.com", "netflix.com", "whatsapp.com",
        "instagram.com", "facebook.com", "x.com", "twitter.com", "linkedin.com",
        "wikipedia.org", "android.com", "developer.android.com", "kotlinlang.org",
        "sbi.co.in", "hdfcbank.com", "icicibank.com", "fedex.com", "dhl.com", "ups.com",
        "stripe.com", "cloudflare.com", "openai.com", "telegram.org"
    )

    private val shorteners = setOf(
        "bit.ly", "tinyurl.com", "t.co", "is.gd", "rb.gy", "cutt.ly",
        "shorturl.at", "goo.gl", "ow.ly", "buff.ly", "tiny.cc", "rebrand.ly"
    )

    private val highRiskTlds = setOf(
        "xyz", "top", "click", "zip", "tk", "ml", "ga", "cf", "gq",
        "buzz", "work", "support", "rest", "shop", "win", "icu", "cyou", "cfd", "sbs", "vip", "loan"
    )

    private val brandOfficialMap = mapOf(
        "paypal" to listOf("paypal.com"),
        "amazon" to listOf("amazon.com", "amazon.in", "amazon.co.uk"),
        "apple" to listOf("apple.com", "icloud.com"),
        "google" to listOf("google.com", "gmail.com"),
        "microsoft" to listOf("microsoft.com", "live.com", "office.com", "outlook.com"),
        "netflix" to listOf("netflix.com"),
        "whatsapp" to listOf("whatsapp.com"),
        "instagram" to listOf("instagram.com"),
        "facebook" to listOf("facebook.com", "meta.com"),
        "linkedin" to listOf("linkedin.com"),
        "sbi" to listOf("sbi.co.in", "onlinesbi.sbi"),
        "hdfc" to listOf("hdfcbank.com"),
        "icici" to listOf("icicibank.com"),
        "fedex" to listOf("fedex.com"),
        "dhl" to listOf("dhl.com"),
        "ups" to listOf("ups.com"),
        "binance" to listOf("binance.com"),
        "coinbase" to listOf("coinbase.com")
    )

    private val credentialKeywords = mapOf(
        "login" to 8, "signin" to 8, "sign-in" to 8, "verify" to 10,
        "verification" to 10, "password" to 10, "passwd" to 10, "credential" to 12,
        "unlock" to 9, "webscr" to 14, "secure-login" to 14, "account-update" to 14,
        "kyc" to 14, "otp" to 14, "pin" to 8
    )

    private val urgencyKeywords = mapOf(
        "urgent" to 9, "suspended" to 12, "suspend" to 10, "locked" to 10,
        "expire" to 9, "immediately" to 9, "24hours" to 11, "24-hour" to 11,
        "final-notice" to 12, "deactivate" to 11, "warning" to 8, "alert" to 6
    )

    private val lureKeywords = mapOf(
        "winner" to 11, "lottery" to 13, "prize" to 11, "claim" to 10,
        "free" to 7, "refund" to 10, "bonus" to 8, "airdrop" to 14,
        "giveaway" to 12, "giftcard" to 12, "crypto" to 8, "reward" to 9,
        "parcel" to 8, "customs" to 10, "delivery" to 6, "apk" to 18, "download" to 6
    )

    private val ipv4Regex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

    fun analyze(
        rawUrl: String,
        sourceApp: SupportedAppType = SupportedAppType.WHATSAPP,
        messageContext: String = "",
        sensitivityMode: SensitivityMode = SensitivityMode.STANDARD,
        blockedDomains: Set<String> = emptySet(),
        remoteReputationScore: Int? = null,
        isSimulated: Boolean = false
    ): ScanRecord {
        val normalizedUrl = UrlUtils.normalizeUrl(rawUrl)
        val lowerUrl = normalizedUrl.lowercase(Locale.ROOT)
        val domain = UrlUtils.extractHost(normalizedUrl)
        val pathAndQuery = try {
            val uri = URI(normalizedUrl)
            buildString {
                append(uri.rawPath.orEmpty())
                if (!uri.rawQuery.isNullOrBlank()) {
                    append("?")
                    append(uri.rawQuery)
                }
            }.lowercase(Locale.ROOT)
        } catch (_: Exception) {
            lowerUrl.substringAfter(domain, "")
        }

        val factors = mutableListOf<RiskFactor>()
        var score = 0
        var primaryCategory = ThreatCategory.NONE

        // 1. User Blocklist Check
        val isBlockedByUser = blockedDomains.any { blocked ->
            domain == blocked || domain.endsWith(".$blocked")
        }
        if (isBlockedByUser) {
            score = 96
            primaryCategory = ThreatCategory.BLOCKED_DOMAIN
            factors.add(
                RiskFactor(
                    title = "Blocked Domain Match",
                    detail = "You previously blocked $domain in LinkGuard AI.",
                    scoreImpact = 96,
                    category = "Reputation",
                    isWarning = true
                )
            )
        }

        // 2. Trusted Official Domain Check
        val isTrusted = isOfficialDomain(domain, trustedDomains)
        if (isTrusted && !isBlockedByUser) {
            factors.add(
                RiskFactor(
                    title = "Verified Official Domain",
                    detail = "$domain matches a known trusted platform domain.",
                    scoreImpact = -18,
                    category = "Reputation",
                    isWarning = false
                )
            )
            score -= 18
        }

        // 3. Transport Security (HTTPS vs HTTP)
        if (lowerUrl.startsWith("http://")) {
            score += 15
            factors.add(
                RiskFactor(
                    title = "Unencrypted HTTP Connection",
                    detail = "Uses http:// instead of encrypted https:// transport.",
                    scoreImpact = 15,
                    category = "Protocol",
                    isWarning = true
                )
            )
        } else {
            factors.add(
                RiskFactor(
                    title = "HTTPS Transport Detected",
                    detail = "Link uses encrypted HTTPS scheme (note: phishing sites can still use HTTPS).",
                    scoreImpact = 0,
                    category = "Protocol",
                    isWarning = false
                )
            )
        }

        // 4. Raw IP Address Host
        if (ipv4Regex.matches(domain)) {
            score += 32
            if (primaryCategory == ThreatCategory.NONE) primaryCategory = ThreatCategory.MALWARE_INDICATOR
            factors.add(
                RiskFactor(
                    title = "Raw IP Address Host",
                    detail = "URL points directly to numeric IP $domain instead of a registered domain.",
                    scoreImpact = 32,
                    category = "Structure",
                    isWarning = true
                )
            )
        }

        // 5. Punycode / Homograph Spoofing
        val hasNonAscii = domain.any { it.code > 127 }
        if (domain.contains("xn--") || hasNonAscii) {
            score += 30
            if (primaryCategory == ThreatCategory.NONE) primaryCategory = ThreatCategory.HOMOGRAPH
            factors.add(
                RiskFactor(
                    title = "Homograph / Punycode Detected",
                    detail = "Domain contains encoded international or lookalike characters.",
                    scoreImpact = 30,
                    category = "Spoofing",
                    isWarning = true
                )
            )
        }

        // 6. @ Userinfo Redirection Trick
        val authorityPart = lowerUrl.substringAfter("://").substringBefore("/")
        if (authorityPart.contains("@")) {
            score += 28
            primaryCategory = ThreatCategory.PHISHING
            factors.add(
                RiskFactor(
                    title = "@ Redirection Obfuscation",
                    detail = "Contains '@' before the host to disguise the true destination.",
                    scoreImpact = 28,
                    category = "Structure",
                    isWarning = true
                )
            )
        }

        // 7. Brand Impersonation / Typosquatting
        var spoofedBrand: String? = null
        if (!isTrusted) {
            for ((brand, officialList) in brandOfficialMap) {
                if (domain.contains(brand) && officialList.none { domain == it || domain.endsWith(".$it") }) {
                    spoofedBrand = brand
                    break
                }
            }
        }
        if (spoofedBrand != null) {
            score += 34
            primaryCategory = ThreatCategory.BRAND_IMPERSONATION
            factors.add(
                RiskFactor(
                    title = "Brand Impersonation (${spoofedBrand.replaceFirstChar { it.uppercase() }})",
                    detail = "Host '$domain' references '$spoofedBrand' without belonging to its official domain.",
                    scoreImpact = 34,
                    category = "Reputation",
                    isWarning = true
                )
            )
        }

        // 8. High-Abuse TLD
        val tld = domain.substringAfterLast(".", "")
        if (tld in highRiskTlds) {
            score += 20
            if (primaryCategory == ThreatCategory.NONE) primaryCategory = ThreatCategory.PHISHING
            factors.add(
                RiskFactor(
                    title = "High-Risk TLD (.$tld)",
                    detail = "The .$tld extension is frequently used in disposable phishing campaigns.",
                    scoreImpact = 20,
                    category = "Reputation",
                    isWarning = true
                )
            )
        }

        // 9. URL Shortener Redirect Risk
        if (shorteners.any { domain == it || domain.endsWith(".$it") }) {
            score += 18
            if (primaryCategory == ThreatCategory.NONE) primaryCategory = ThreatCategory.SHORTENED_REDIRECT
            factors.add(
                RiskFactor(
                    title = "Shortened URL Obfuscation",
                    detail = "Domain $domain masks the final landing URL behind a redirect.",
                    scoreImpact = 18,
                    category = "Redirect",
                    isWarning = true
                )
            )
        }

        // 10. Structural Complexity (subdomains, length, hyphens, double slash, port, encoding, entropy)
        val labels = domain.split(".").filter { it.isNotBlank() }
        if (labels.size >= 4) {
            score += 14
            factors.add(
                RiskFactor(
                    title = "Excessive Subdomains (${labels.size} levels)",
                    detail = "Deep subdomain nesting is commonly used to mimic trusted sites.",
                    scoreImpact = 14,
                    category = "Structure",
                    isWarning = true
                )
            )
        }

        val hyphens = domain.count { it == '-' }
        if (hyphens >= 2) {
            val impact = if (hyphens >= 3) 14 else 8
            score += impact
            factors.add(
                RiskFactor(
                    title = "Multiple Hyphens in Domain ($hyphens)",
                    detail = "Phishing domains often chain words with hyphens.",
                    scoreImpact = impact,
                    category = "Structure",
                    isWarning = true
                )
            )
        }

        if (normalizedUrl.length > 75) {
            val impact = if (normalizedUrl.length > 120) 14 else 8
            score += impact
            factors.add(
                RiskFactor(
                    title = "Long URL Structure (${normalizedUrl.length} chars)",
                    detail = "Unusually long URLs can hide suspicious parameters on mobile screens.",
                    scoreImpact = impact,
                    category = "Structure",
                    isWarning = true
                )
            )
        }

        if (pathAndQuery.contains("//")) {
            score += 10
            factors.add(
                RiskFactor(
                    title = "Double Slash in Path",
                    detail = "Path contains '//' which may signal an open redirect parameter.",
                    scoreImpact = 10,
                    category = "Structure",
                    isWarning = true
                )
            )
        }

        val portRegex = Regex(""":(\d{2,5})(?:/|$)""")
        val portMatch = portRegex.find(authorityPart)
        if (portMatch != null) {
            val port = portMatch.groupValues[1].toIntOrNull()
            if (port != null && port != 80 && port != 443) {
                score += 14
                factors.add(
                    RiskFactor(
                        title = "Non-Standard Port (:$port)",
                        detail = "Legitimate web services rarely link to custom port :$port.",
                        scoreImpact = 14,
                        category = "Protocol",
                        isWarning = true
                    )
                )
            }
        }

        val percentEncodings = Regex("""%[0-9a-fA-F]{2}""").findAll(lowerUrl).count()
        if (percentEncodings >= 3) {
            score += 8
            factors.add(
                RiskFactor(
                    title = "Heavy URL Encoding ($percentEncodings sequences)",
                    detail = "Encoded characters may attempt to evade keyword filters.",
                    scoreImpact = 8,
                    category = "Obfuscation",
                    isWarning = true
                )
            )
        }

        val hostEntropy = shannonEntropy(domain.substringBeforeLast("."))
        if (hostEntropy >= 3.85 && domain.length >= 14) {
            score += 12
            factors.add(
                RiskFactor(
                    title = "High Domain Entropy (${"%.2f".format(hostEntropy)})",
                    detail = "Host resembles an algorithmically generated domain (DGA).",
                    scoreImpact = 12,
                    category = "AI Pattern",
                    isWarning = true
                )
            )
        }

        // 11. Keyword Scoring (URL + Notification Context)
        val combinedText = "$lowerUrl ${messageContext.lowercase(Locale.ROOT)}"
        val matchedCreds = credentialKeywords.entries.filter { combinedText.contains(it.key) }
        val matchedUrgency = urgencyKeywords.entries.filter { combinedText.contains(it.key) }
        val matchedLures = lureKeywords.entries.filter { combinedText.contains(it.key) }

        if (!isTrusted) {
            if (matchedCreds.isNotEmpty()) {
                val impact = matchedCreds.sumOf { it.value }.coerceAtMost(24)
                score += impact
                if (primaryCategory == ThreatCategory.NONE) {
                    primaryCategory = ThreatCategory.CREDENTIAL_HARVEST
                }
                factors.add(
                    RiskFactor(
                        title = "Credential Phishing Keywords",
                        detail = "Matched: ${matchedCreds.take(4).joinToString { it.key }}",
                        scoreImpact = impact,
                        category = "Content AI",
                        isWarning = true
                    )
                )
            }
            if (matchedUrgency.isNotEmpty()) {
                val impact = matchedUrgency.sumOf { it.value }.coerceAtMost(20)
                score += impact
                if (primaryCategory == ThreatCategory.NONE) {
                    primaryCategory = if (sourceApp == SupportedAppType.SMS) {
                        ThreatCategory.SMISHING
                    } else {
                        ThreatCategory.PHISHING
                    }
                }
                factors.add(
                    RiskFactor(
                        title = "Urgency / Pressure Tactics",
                        detail = "Matched: ${matchedUrgency.take(4).joinToString { it.key }}",
                        scoreImpact = impact,
                        category = "Content AI",
                        isWarning = true
                    )
                )
            }
            if (matchedLures.isNotEmpty()) {
                val impact = matchedLures.sumOf { it.value }.coerceAtMost(24)
                score += impact
                if (matchedLures.any { it.key == "apk" }) {
                    primaryCategory = ThreatCategory.MALWARE_INDICATOR
                } else if (primaryCategory == ThreatCategory.NONE) {
                    primaryCategory = if (sourceApp == SupportedAppType.SMS) {
                        ThreatCategory.SMISHING
                    } else {
                        ThreatCategory.PHISHING
                    }
                }
                factors.add(
                    RiskFactor(
                        title = "Scam / Lure Keywords",
                        detail = "Matched: ${matchedLures.take(4).joinToString { it.key }}",
                        scoreImpact = impact,
                        category = "Content AI",
                        isWarning = true
                    )
                )
            }
        }

        // 12. Optional Remote Threat Intel Signal
        if (remoteReputationScore != null) {
            val blendedImpact = (remoteReputationScore / 4).coerceIn(0, 25)
            score += blendedImpact
            factors.add(
                RiskFactor(
                    title = "Cloud Threat Intel Match",
                    detail = "Remote reputation reported risk index $remoteReputationScore/100.",
                    scoreImpact = blendedImpact,
                    category = "Cloud Intel",
                    isWarning = remoteReputationScore >= 40
                )
            )
        }

        // 13. Sensitivity Mode Adjustment (applies only when at least one warning exists)
        val hasWarnings = factors.any { it.isWarning }
        if (hasWarnings && sensitivityMode.scoreOffset > 0 && !isBlockedByUser) {
            score += sensitivityMode.scoreOffset
            factors.add(
                RiskFactor(
                    title = "${sensitivityMode.displayName} Sensitivity Boost",
                    detail = "Applied +${sensitivityMode.scoreOffset} weight per your protection profile.",
                    scoreImpact = sensitivityMode.scoreOffset,
                    category = "Policy",
                    isWarning = true
                )
            )
        }

        val finalScore = score.coerceIn(0, 100)
        val riskLevel = when {
            finalScore >= 65 -> RiskLevel.DANGEROUS
            finalScore >= 30 -> RiskLevel.SUSPICIOUS
            else -> RiskLevel.SAFE
        }

        if (riskLevel != RiskLevel.SAFE && primaryCategory == ThreatCategory.NONE) {
            primaryCategory = if (sourceApp == SupportedAppType.SMS) {
                ThreatCategory.SMISHING
            } else {
                ThreatCategory.PHISHING
            }
        }
        if (riskLevel == RiskLevel.SAFE) {
            primaryCategory = ThreatCategory.NONE
            if (factors.none { !it.isWarning && it.scoreImpact < 0 }) {
                factors.add(
                    RiskFactor(
                        title = "Clean URL Structure",
                        detail = "No phishing patterns, spoofed brands, or high-abuse TLDs detected.",
                        scoreImpact = 0,
                        category = "AI Pattern",
                        isWarning = false
                    )
                )
            }
        }

        val summary = when (riskLevel) {
            RiskLevel.SAFE -> "No strong phishing, spoofing, or malware indicators were found for $domain."
            RiskLevel.SUSPICIOUS -> "Multiple caution signals were found in $domain. Verify the sender before opening."
            RiskLevel.DANGEROUS -> "High-confidence ${primaryCategory.displayName.lowercase(Locale.ROOT)} detected targeting $domain. Do not tap or enter credentials."
        }

        val recommendation = when (riskLevel) {
            RiskLevel.SAFE -> "Still avoid sharing passwords or OTP codes unless you initiated the request."
            RiskLevel.SUSPICIOUS -> "Confirm this link directly through the official app or website rather than tapping."
            RiskLevel.DANGEROUS -> "Block this domain immediately, delete the message, and warn the sender if compromised."
        }

        return ScanRecord(
            url = normalizedUrl,
            defangedUrl = UrlUtils.defangUrl(normalizedUrl),
            domain = domain,
            sourceAppId = sourceApp.id,
            sourceAppName = sourceApp.displayName,
            messagePreview = messageContext.ifBlank { "Manual link scan via LinkGuard AI" },
            riskScore = finalScore,
            riskLevel = riskLevel,
            threatCategory = primaryCategory,
            summary = summary,
            recommendation = recommendation,
            factors = factors.sortedByDescending { it.scoreImpact },
            isBlocked = isBlockedByUser,
            isSimulated = isSimulated,
            timestamp = System.currentTimeMillis()
        )
    }

    private fun isOfficialDomain(host: String, allowlist: Set<String>): Boolean {
        return allowlist.any { official ->
            host == official || host.endsWith(".$official")
        }
    }

    private fun shannonEntropy(input: String): Double {
        if (input.isEmpty()) return 0.0
        val counts = mutableMapOf<Char, Int>()
        for (ch in input) {
            counts[ch] = (counts[ch] ?: 0) + 1
        }
        val length = input.length.toDouble()
        var entropy = 0.0
        for (count in counts.values) {
            val p = count / length
            entropy -= p * (ln(p) / ln(2.0))
        }
        return entropy
    }
}
