package com.example.linkguard.domain.model

enum class RiskLevel(val displayName: String) {
    SAFE("Safe"),
    SUSPICIOUS("Suspicious"),
    DANGEROUS("Dangerous")
}

enum class ThreatCategory(val displayName: String) {
    NONE("No Threat Detected"),
    PHISHING("Phishing Attempt"),
    SMISHING("SMS Smishing"),
    BRAND_IMPERSONATION("Brand Impersonation"),
    HOMOGRAPH("Homograph / Spoofed Domain"),
    SHORTENED_REDIRECT("Suspicious Shortened Link"),
    MALWARE_INDICATOR("High-Risk Malware Vector"),
    CREDENTIAL_HARVEST("Credential Harvesting"),
    BLOCKED_DOMAIN("User-Blocked Domain")
}

enum class SensitivityMode(val displayName: String, val scoreOffset: Int, val description: String) {
    STANDARD("Standard", 0, "Balanced detection with minimal false positives."),
    HIGH("High", 8, "Stricter scoring on shortened URLs and urgent keywords."),
    PARANOID("Maximum", 15, "Flags any unusual structure, new TLD, or redirect.")
}

enum class SupportedAppType(
    val id: String,
    val displayName: String,
    val packageName: String,
    val shortLabel: String,
    val description: String,
    val riskFocus: String
) {
    WHATSAPP(
        id = "whatsapp",
        displayName = "WhatsApp",
        packageName = "com.whatsapp",
        shortLabel = "WA",
        description = "Scans forwarded messages, group chats, and business DMs for scam links.",
        riskFocus = "Prize scams, fake KYC & OTP theft"
    ),
    INSTAGRAM(
        id = "instagram",
        displayName = "Instagram",
        packageName = "com.instagram.android",
        shortLabel = "IG",
        description = "Protects against DM phishing, fake blue-tick verification, and promo links.",
        riskFocus = "Account suspension & follower scams"
    ),
    FACEBOOK(
        id = "facebook",
        displayName = "Facebook",
        packageName = "com.facebook.katana",
        shortLabel = "FB",
        description = "Checks Messenger and feed notification links before you tap.",
        riskFocus = "Lookalike domains & marketplace fraud"
    ),
    X_TWITTER(
        id = "x",
        displayName = "X (Twitter)",
        packageName = "com.twitter.android",
        shortLabel = "X",
        description = "Monitors shortened t.co links, reply spam, and crypto giveaway traps.",
        riskFocus = "Shortened redirects & airdrop phishing"
    ),
    LINKEDIN(
        id = "linkedin",
        displayName = "LinkedIn",
        packageName = "com.linkedin.android",
        shortLabel = "IN",
        description = "Guards against fake recruiter messages and cloned login portals.",
        riskFocus = "Credential harvesting & job scams"
    ),
    SMS(
        id = "sms",
        displayName = "SMS Messages",
        packageName = "com.google.android.apps.messaging",
        shortLabel = "SMS",
        description = "Defends against banking smishing, fake parcel alerts, and OTP links.",
        riskFocus = "Smishing, fake delivery & bank alerts"
    ),
    TELEGRAM(
        id = "telegram",
        displayName = "Telegram",
        packageName = "org.telegram.messenger",
        shortLabel = "TG",
        description = "Inspects channel broadcasts and bot messages containing external URLs.",
        riskFocus = "Crypto scams & malware APK links"
    ),
    GMAIL(
        id = "gmail",
        displayName = "Gmail",
        packageName = "com.google.android.gm",
        shortLabel = "GM",
        description = "Flags risky links surfaced in incoming email notifications.",
        riskFocus = "Invoice fraud & spoofed corporate login"
    );

    companion object {
        fun fromId(id: String): SupportedAppType =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: WHATSAPP

        fun fromPackageName(pkg: String): SupportedAppType? = when {
            pkg == "com.whatsapp" || pkg == "com.whatsapp.w4b" -> WHATSAPP
            pkg == "com.instagram.android" -> INSTAGRAM
            pkg == "com.facebook.katana" || pkg == "com.facebook.orca" -> FACEBOOK
            pkg == "com.twitter.android" || pkg == "com.twitter.android.lite" -> X_TWITTER
            pkg == "com.linkedin.android" -> LINKEDIN
            pkg.contains("messaging") || pkg.contains("mms") || pkg.contains("sms") -> SMS
            pkg == "org.telegram.messenger" -> TELEGRAM
            pkg == "com.google.android.gm" -> GMAIL
            else -> null
        }

        val dedicatedDetectionApps: List<SupportedAppType> = listOf(
            WHATSAPP, INSTAGRAM, FACEBOOK, X_TWITTER, LINKEDIN, SMS
        )
    }
}

data class RiskFactor(
    val title: String,
    val detail: String,
    val scoreImpact: Int,
    val category: String,
    val isWarning: Boolean
)

data class ScanRecord(
    val id: Long = 0L,
    val url: String,
    val defangedUrl: String,
    val domain: String,
    val sourceAppId: String,
    val sourceAppName: String,
    val messagePreview: String,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val threatCategory: ThreatCategory,
    val summary: String,
    val recommendation: String,
    val factors: List<RiskFactor>,
    val isBlocked: Boolean = false,
    val isDismissed: Boolean = false,
    val isSimulated: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class ProtectedApp(
    val appType: SupportedAppType,
    val isEnabled: Boolean,
    val totalScanned: Int = 0,
    val threatsBlocked: Int = 0
)

data class UserProfile(
    val id: Long = 0L,
    val fullName: String,
    val email: String,
    val planName: String = "LinkGuard Shield",
    val createdAt: Long = System.currentTimeMillis()
)

data class ProtectionPreferences(
    val isOnboardingComplete: Boolean = false,
    val isSetupComplete: Boolean = false,
    val isMonitoringEnabled: Boolean = true,
    val instantPopupAlerts: Boolean = true,
    val autoBlockHighRisk: Boolean = true,
    val sensitivityMode: SensitivityMode = SensitivityMode.STANDARD,
    val activeUserEmail: String? = null,
    val activeUserName: String? = null
)

data class ThreatAnalytics(
    val totalScanned: Int,
    val safeCount: Int,
    val suspiciousCount: Int,
    val dangerousCount: Int,
    val blockedCount: Int,
    val safetyScore: Int,
    val topTargetedApps: List<Pair<SupportedAppType, Int>>,
    val categoryBreakdown: List<Pair<ThreatCategory, Int>>,
    val dailyScans: List<Pair<String, Int>>,
    val dailyThreats: List<Pair<String, Int>>
)

data class ThreatInsight(
    val id: String,
    val title: String,
    val description: String,
    val severity: RiskLevel,
    val actionLabel: String? = null,
    val actionAppId: String? = null
)
