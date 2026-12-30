package com.example.linkguard.presentation.navigation

import com.example.linkguard.utils.UrlUtils

/**
 * Complete 30-screen navigation route registry for LINKGUARD AI.
 */
object ScreenRoutes {
    // 01 - Splash Screen
    const val SPLASH = "splash"
    // 02 - Get Started Screen
    const val GET_STARTED = "get_started"
    // 03 - Original Figma Frame 03 (AI Link Intelligence showcase)
    const val FRAME_03 = "frame_03"
    // 04 - How It Works Screen
    const val HOW_IT_WORKS = "how_it_works"
    // 05 - Create Account Screen
    const val REGISTER = "register"
    // 06 - Login Screen
    const val LOGIN = "login"
    // 07 - Password Recovery Screen
    const val PASSWORD_RECOVERY = "password_recovery"
    // 08 - Protection Setup Screen
    const val PROTECTION_SETUP = "protection_setup"
    // 09 - Protected Apps Selection Screen
    const val PROTECTED_APPS_SELECTION = "protected_apps_selection"
    // 10 - Notification Access Screen
    const val NOTIFICATION_ACCESS = "notification_access"
    // 11 - Setup Complete Screen
    const val SETUP_COMPLETE = "setup_complete"
    // 12 - Protection Dashboard
    const val DASHBOARD = "dashboard"
    // 13 - Live Monitor Screen
    const val LIVE_MONITOR = "live_monitor"
    // 14 - WhatsApp Detection Screen
    const val DETECTION_WHATSAPP = "detection_whatsapp"
    // 15 - Instagram Detection Screen
    const val DETECTION_INSTAGRAM = "detection_instagram"
    // 16 - Facebook Detection Screen
    const val DETECTION_FACEBOOK = "detection_facebook"
    // 17 - X (Twitter) Detection Screen
    const val DETECTION_X = "detection_x"
    // 18 - LinkedIn Detection Screen
    const val DETECTION_LINKEDIN = "detection_linkedin"
    // 19 - SMS Detection Screen
    const val DETECTION_SMS = "detection_sms"
    // 20 - AI Link Analysis Screen
    const val AI_ANALYSIS = "ai_analysis?url={url}&appId={appId}&scanId={scanId}"
    // 21 - Safe Link Result Screen
    const val RESULT_SAFE = "result_safe/{scanId}"
    // 22 - Suspicious Link Result Screen
    const val RESULT_SUSPICIOUS = "result_suspicious/{scanId}"
    // 23 - Dangerous Link Result Screen
    const val RESULT_DANGEROUS = "result_dangerous/{scanId}"
    // 24 - Instant Warning Popup
    const val WARNING_POPUP = "warning_popup/{scanId}"
    // 25 - Notification History Screen
    const val HISTORY = "history"
    // 26 - Threat Reports Screen
    const val THREAT_REPORTS = "reports"
    // 27 - AI Protection Insights Screen
    const val AI_INSIGHTS = "ai_insights"
    // 28 - Protected Applications Management Screen
    const val APPLICATIONS_MANAGEMENT = "applications_management"
    // 29 - Profile and Settings Screen
    const val PROFILE_SETTINGS = "profile"
    // 30 - Final Protection Success Screen
    const val FINAL_SUCCESS = "final_success"

    fun detectionRouteForApp(appId: String): String = when (appId.lowercase()) {
        "whatsapp" -> DETECTION_WHATSAPP
        "instagram" -> DETECTION_INSTAGRAM
        "facebook" -> DETECTION_FACEBOOK
        "x", "twitter" -> DETECTION_X
        "linkedin" -> DETECTION_LINKEDIN
        "sms" -> DETECTION_SMS
        else -> APPLICATIONS_MANAGEMENT
    }

    fun aiAnalysisRoute(url: String = "", appId: String = "whatsapp", scanId: Long = -1L): String {
        val encodedUrl = UrlUtils.encodeForRoute(url)
        return "ai_analysis?url=$encodedUrl&appId=$appId&scanId=$scanId"
    }

    fun resultSafeRoute(scanId: Long): String = "result_safe/$scanId"
    fun resultSuspiciousRoute(scanId: Long): String = "result_suspicious/$scanId"
    fun resultDangerousRoute(scanId: Long): String = "result_dangerous/$scanId"
    fun warningPopupRoute(scanId: Long): String = "warning_popup/$scanId"
}
