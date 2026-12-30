package com.example.linkguard.data.datasource

import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.usecase.SecurityAnalysisEngine
import javax.inject.Inject

/**
 * Generates initial sample records by passing realistic URLs through the
 * actual deterministic SecurityAnalysisEngine (no hardcoded random scores).
 */
class DemoSeedData @Inject constructor(
    private val engine: SecurityAnalysisEngine
) {
    fun buildInitialScans(nowMillis: Long = System.currentTimeMillis()): List<ScanRecord> {
        val hour = 3_600_000L
        val day = 86_400_000L

        val samples = listOf(
            SeedItem(
                url = "https://secure-paypal-login-verify.xyz/account/unlock",
                app = SupportedAppType.WHATSAPP,
                message = "URGENT: Your PayPal account is suspended. Verify login within 24hours.",
                offsetMillis = hour * 1,
                blocked = true
            ),
            SeedItem(
                url = "https://developer.android.com/jetpack/compose",
                app = SupportedAppType.LINKEDIN,
                message = "Check out the updated Jetpack Compose guide from our engineering team.",
                offsetMillis = hour * 3,
                blocked = false
            ),
            SeedItem(
                url = "http://bit.ly/claim-free-prize-now",
                app = SupportedAppType.X_TWITTER,
                message = "Claim your free crypto airdrop giveaway before it expires!",
                offsetMillis = hour * 6,
                blocked = false
            ),
            SeedItem(
                url = "http://sbi-kyc-update-alert.top/otp/verify",
                app = SupportedAppType.SMS,
                message = "Dear customer, your SBI KYC will expire immediately. Update OTP now.",
                offsetMillis = day * 1 + hour * 2,
                blocked = true
            ),
            SeedItem(
                url = "https://instagram-blue-tick-verify.click/badge",
                app = SupportedAppType.INSTAGRAM,
                message = "Congratulations! Confirm your Instagram password to claim verification.",
                offsetMillis = day * 1 + hour * 8,
                blocked = true
            ),
            SeedItem(
                url = "https://github.com/kotlin/kotlinx.coroutines",
                app = SupportedAppType.WHATSAPP,
                message = "Sharing the coroutines repo for the Android sprint.",
                offsetMillis = day * 2 + hour * 4,
                blocked = false
            ),
            SeedItem(
                url = "http://185.220.101.44:8080/fedex-parcel-delivery.apk",
                app = SupportedAppType.SMS,
                message = "Customs hold on your parcel. Download tracking app to release delivery.",
                offsetMillis = day * 2 + hour * 10,
                blocked = true
            ),
            SeedItem(
                url = "https://tinyurl.com/fb-marketplace-refund",
                app = SupportedAppType.FACEBOOK,
                message = "Buyer sent a refund link for your Facebook Marketplace listing.",
                offsetMillis = day * 3 + hour * 5,
                blocked = false
            ),
            SeedItem(
                url = "https://linkedin-job-offer-portal.support/signin",
                app = SupportedAppType.LINKEDIN,
                message = "Remote Architect role! Sign in to review your bonus offer letter.",
                offsetMillis = day * 4 + hour * 3,
                blocked = true
            ),
            SeedItem(
                url = "https://www.amazon.in/gp/help/customer/display.html",
                app = SupportedAppType.FACEBOOK,
                message = "Official Amazon help page shared in family group.",
                offsetMillis = day * 5 + hour * 6,
                blocked = false
            )
        )

        return samples.map { item ->
            engine.analyze(
                rawUrl = item.url,
                sourceApp = item.app,
                messageContext = item.message,
                sensitivityMode = SensitivityMode.STANDARD,
                isSimulated = true
            ).copy(
                isBlocked = item.blocked,
                timestamp = nowMillis - item.offsetMillis
            )
        }
    }

    private data class SeedItem(
        val url: String,
        val app: SupportedAppType,
        val message: String,
        val offsetMillis: Long,
        val blocked: Boolean
    )
}
