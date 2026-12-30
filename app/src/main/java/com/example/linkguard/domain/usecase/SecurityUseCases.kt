package com.example.linkguard.domain.usecase

import com.example.linkguard.domain.model.ProtectedApp
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.model.ThreatAnalytics
import com.example.linkguard.domain.model.ThreatCategory
import com.example.linkguard.domain.model.ThreatInsight
import com.example.linkguard.domain.repository.BlockedDomainRepository
import com.example.linkguard.domain.repository.PreferencesRepository
import com.example.linkguard.domain.repository.ScanRepository
import com.example.linkguard.domain.repository.ThreatIntelRepository
import com.example.linkguard.utils.TimeUtils
import com.example.linkguard.utils.UrlUtils
import kotlinx.coroutines.flow.first
import java.util.Calendar
import javax.inject.Inject

class AnalyzeLinkUseCase @Inject constructor(
    private val engine: SecurityAnalysisEngine,
    private val scanRepository: ScanRepository,
    private val blockedDomainRepository: BlockedDomainRepository,
    private val preferencesRepository: PreferencesRepository,
    private val threatIntelRepository: ThreatIntelRepository
) {
    suspend operator fun invoke(
        rawUrl: String,
        sourceApp: SupportedAppType = SupportedAppType.WHATSAPP,
        messageContext: String = "",
        persist: Boolean = true,
        isSimulated: Boolean = false
    ): ScanRecord {
        val prefs = preferencesRepository.preferencesFlow.first()
        val domain = UrlUtils.extractHost(rawUrl)
        val blocked = blockedDomainRepository.observeBlockedDomains().first()
        val remoteScore = threatIntelRepository.checkDomainReputation(domain).getOrNull()

        val result = engine.analyze(
            rawUrl = rawUrl,
            sourceApp = sourceApp,
            messageContext = messageContext,
            sensitivityMode = prefs.sensitivityMode,
            blockedDomains = blocked,
            remoteReputationScore = remoteScore,
            isSimulated = isSimulated
        )

        val autoBlocked = prefs.autoBlockHighRisk && result.riskLevel == RiskLevel.DANGEROUS
        val finalRecord = result.copy(isBlocked = result.isBlocked || autoBlocked)

        if (!persist) return finalRecord

        if (autoBlocked && !result.isBlocked) {
            blockedDomainRepository.blockDomain(
                domain = finalRecord.domain,
                reason = finalRecord.threatCategory.displayName
            )
        }
        val id = scanRepository.insertScan(finalRecord)
        return finalRecord.copy(id = id)
    }
}

class ComputeThreatAnalyticsUseCase @Inject constructor() {
    operator fun invoke(scans: List<ScanRecord>): ThreatAnalytics {
        val total = scans.size
        val safe = scans.count { it.riskLevel == RiskLevel.SAFE }
        val suspicious = scans.count { it.riskLevel == RiskLevel.SUSPICIOUS }
        val dangerous = scans.count { it.riskLevel == RiskLevel.DANGEROUS }
        val blocked = scans.count { it.isBlocked }

        val safetyScore = if (total == 0) {
            98
        } else {
            val unblockedDangerous = scans.count { it.riskLevel == RiskLevel.DANGEROUS && !it.isBlocked }
            val penalty = (unblockedDangerous * 10 + suspicious * 3).coerceAtMost(60)
            (100 - penalty).coerceIn(35, 100)
        }

        val topApps = scans
            .groupBy { SupportedAppType.fromId(it.sourceAppId) }
            .mapValues { it.value.size }
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        val categories = scans
            .filter { it.threatCategory != ThreatCategory.NONE }
            .groupBy { it.threatCategory }
            .mapValues { it.value.size }
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        // Build 7-day trend buckets
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val dailyScans = mutableListOf<Pair<String, Int>>()
        val dailyThreats = mutableListOf<Pair<String, Int>>()
        for (daysAgo in 6 downTo 0) {
            cal.timeInMillis = now - daysAgo * 86_400_000L
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val start = cal.timeInMillis
            val end = start + 86_400_000L
            val label = TimeUtils.formatShortDay(start)
            val dayScans = scans.filter { it.timestamp in start until end }
            dailyScans.add(label to dayScans.size)
            dailyThreats.add(label to dayScans.count { it.riskLevel != RiskLevel.SAFE })
        }

        return ThreatAnalytics(
            totalScanned = total,
            safeCount = safe,
            suspiciousCount = suspicious,
            dangerousCount = dangerous,
            blockedCount = blocked,
            safetyScore = safetyScore,
            topTargetedApps = topApps,
            categoryBreakdown = categories,
            dailyScans = dailyScans,
            dailyThreats = dailyThreats
        )
    }
}

class GenerateInsightsUseCase @Inject constructor() {
    operator fun invoke(
        scans: List<ScanRecord>,
        apps: List<ProtectedApp>,
        sensitivityMode: SensitivityMode,
        listenerGranted: Boolean
    ): List<ThreatInsight> {
        val insights = mutableListOf<ThreatInsight>()

        if (!listenerGranted) {
            insights.add(
                ThreatInsight(
                    id = "listener_missing",
                    title = "Enable Android Notification Access",
                    description = "Real-time monitoring is inactive until you grant Notification Access in Android Settings.",
                    severity = RiskLevel.DANGEROUS,
                    actionLabel = "Grant Access"
                )
            )
        }

        val riskyByApp = scans
            .filter { it.riskLevel != RiskLevel.SAFE }
            .groupBy { SupportedAppType.fromId(it.sourceAppId) }
            .maxByOrNull { it.value.size }

        if (riskyByApp != null) {
            insights.add(
                ThreatInsight(
                    id = "top_target_app",
                    title = "${riskyByApp.key.displayName} Is Your Top Threat Vector",
                    description = "${riskyByApp.value.size} suspicious or dangerous links originated from ${riskyByApp.key.displayName}. Keep its dedicated shield enabled.",
                    severity = RiskLevel.SUSPICIOUS,
                    actionLabel = "Inspect ${riskyByApp.key.shortLabel}",
                    actionAppId = riskyByApp.key.id
                )
            )
        }

        val disabledHighRisk = apps.filter {
            !it.isEnabled && (it.appType == SupportedAppType.SMS || it.appType == SupportedAppType.WHATSAPP)
        }
        if (disabledHighRisk.isNotEmpty()) {
            val names = disabledHighRisk.joinToString { it.appType.displayName }
            insights.add(
                ThreatInsight(
                    id = "disabled_critical_apps",
                    title = "Critical Messaging Shields Disabled",
                    description = "Monitoring is turned off for $names. These channels carry over 70% of mobile smishing links.",
                    severity = RiskLevel.SUSPICIOUS,
                    actionLabel = "Manage Apps"
                )
            )
        }

        val dangerousCount = scans.count { it.riskLevel == RiskLevel.DANGEROUS }
        if (dangerousCount >= 2 && sensitivityMode == SensitivityMode.STANDARD) {
            insights.add(
                ThreatInsight(
                    id = "upgrade_sensitivity",
                    title = "Consider High Sensitivity Mode",
                    description = "You've encountered $dangerousCount high-risk threats. High mode adds +8 caution weight to shortened links and urgency tactics.",
                    severity = RiskLevel.SUSPICIOUS,
                    actionLabel = "Adjust Policy"
                )
            )
        }

        val unblockedDangerous = scans.count { it.riskLevel == RiskLevel.DANGEROUS && !it.isBlocked }
        if (unblockedDangerous > 0) {
            insights.add(
                ThreatInsight(
                    id = "unblocked_threats",
                    title = "$unblockedDangerous Unblocked High-Risk Link(s)",
                    description = "Open Threat Reports or Notification History to review and permanently block flagged domains.",
                    severity = RiskLevel.DANGEROUS,
                    actionLabel = "Review History"
                )
            )
        }

        val topCategory = scans
            .filter { it.threatCategory != ThreatCategory.NONE }
            .groupBy { it.threatCategory }
            .maxByOrNull { it.value.size }
        if (topCategory != null) {
            insights.add(
                ThreatInsight(
                    id = "dominant_vector",
                    title = "Primary Pattern: ${topCategory.key.displayName}",
                    description = "Our deterministic engine flagged ${topCategory.value.size} links matching ${topCategory.key.displayName.lowercase()} signals.",
                    severity = RiskLevel.SAFE
                )
            )
        }

        if (insights.isEmpty() || listenerGranted) {
            insights.add(
                ThreatInsight(
                    id = "engine_transparent",
                    title = "Explainable Rule Engine Active",
                    description = "Every risk score is computed deterministically from protocol, domain reputation, homograph, entropy, brand spoof, and keyword weights—never random numbers.",
                    severity = RiskLevel.SAFE
                )
            )
        }

        return insights
    }
}
