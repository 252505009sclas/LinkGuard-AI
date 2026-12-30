package com.example.linkguard

import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.model.ThreatCategory
import com.example.linkguard.domain.usecase.SecurityAnalysisEngine
import com.example.linkguard.domain.usecase.UrlExtractor
import com.example.linkguard.utils.UrlUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityAnalysisEngineTest {

    private val engine = SecurityAnalysisEngine()
    private val extractor = UrlExtractor()

    @Test
    fun `trusted official domain scores safe`() {
        val result = engine.analyze(
            rawUrl = "https://developer.android.com/jetpack/compose",
            sourceApp = SupportedAppType.LINKEDIN
        )
        assertEquals(RiskLevel.SAFE, result.riskLevel)
        assertTrue(result.riskScore < 30)
        assertEquals(ThreatCategory.NONE, result.threatCategory)
    }

    @Test
    fun `brand impersonation with high risk tld and phishing keywords scores dangerous`() {
        val result = engine.analyze(
            rawUrl = "http://secure-paypal-login-verify.xyz/account/unlock",
            sourceApp = SupportedAppType.WHATSAPP,
            messageContext = "Urgent! Verify your password within 24hours"
        )
        assertEquals(RiskLevel.DANGEROUS, result.riskLevel)
        assertTrue(result.riskScore >= 65)
        assertTrue(result.factors.any { it.title.contains("Brand Impersonation") })
    }

    @Test
    fun `shortened url with lure scores suspicious or higher`() {
        val result = engine.analyze(
            rawUrl = "https://bit.ly/claim-free-prize-now",
            sourceApp = SupportedAppType.X_TWITTER,
            messageContext = "Claim your free crypto giveaway"
        )
        assertTrue(result.riskLevel == RiskLevel.SUSPICIOUS || result.riskLevel == RiskLevel.DANGEROUS)
        assertTrue(result.riskScore >= 30)
    }

    @Test
    fun `user blocked domain always triggers critical score`() {
        val result = engine.analyze(
            rawUrl = "https://evil-example.com/login",
            blockedDomains = setOf("evil-example.com")
        )
        assertEquals(RiskLevel.DANGEROUS, result.riskLevel)
        assertEquals(ThreatCategory.BLOCKED_DOMAIN, result.threatCategory)
        assertTrue(result.riskScore >= 95)
    }

    @Test
    fun `analysis is deterministic and never random`() {
        val first = engine.analyze("http://sbi-kyc-update.top/otp", SupportedAppType.SMS)
        val second = engine.analyze("http://sbi-kyc-update.top/otp", SupportedAppType.SMS)
        assertEquals(first.riskScore, second.riskScore)
        assertEquals(first.riskLevel, second.riskLevel)
    }

    @Test
    fun `sensitivity mode raises score for warning urls`() {
        val standard = engine.analyze(
            rawUrl = "http://bit.ly/check-update",
            sensitivityMode = SensitivityMode.STANDARD
        )
        val paranoid = engine.analyze(
            rawUrl = "http://bit.ly/check-update",
            sensitivityMode = SensitivityMode.PARANOID
        )
        assertTrue(paranoid.riskScore > standard.riskScore)
    }

    @Test
    fun `url extractor extracts full and bare urls`() {
        val message = "Check https://github.com/kotlin and also visit bit.ly/my-link right now!"
        val urls = extractor.extractUrls(message)
        assertEquals(2, urls.size)
        assertTrue(urls.any { it.contains("github.com") })
        assertTrue(urls.any { it.contains("bit.ly/my-link") })
    }

    @Test
    fun `defang neutralizes clickable scheme and dots`() {
        val defanged = UrlUtils.defangUrl("https://evil.xyz/login")
        assertEquals("hxxps://evil[.]xyz/login", defanged)
    }
}
