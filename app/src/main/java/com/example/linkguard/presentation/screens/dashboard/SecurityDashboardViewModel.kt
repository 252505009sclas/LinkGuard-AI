package com.example.linkguard.presentation.screens.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkguard.domain.model.ProtectedApp
import com.example.linkguard.domain.model.ProtectionPreferences
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.model.ThreatAnalytics
import com.example.linkguard.domain.model.ThreatInsight
import com.example.linkguard.domain.repository.AuthRepository
import com.example.linkguard.domain.repository.BlockedDomainRepository
import com.example.linkguard.domain.repository.PreferencesRepository
import com.example.linkguard.domain.repository.ProtectedAppRepository
import com.example.linkguard.domain.repository.ScanRepository
import com.example.linkguard.domain.usecase.AnalyzeLinkUseCase
import com.example.linkguard.domain.usecase.ComputeThreatAnalyticsUseCase
import com.example.linkguard.domain.usecase.GenerateInsightsUseCase
import com.example.linkguard.utils.NotificationPermissionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val allScans: List<ScanRecord> = emptyList(),
    val protectedApps: List<ProtectedApp> = emptyList(),
    val preferences: ProtectionPreferences = ProtectionPreferences(),
    val analytics: ThreatAnalytics = ThreatAnalytics(
        totalScanned = 0,
        safeCount = 0,
        suspiciousCount = 0,
        dangerousCount = 0,
        blockedCount = 0,
        safetyScore = 98,
        topTargetedApps = emptyList(),
        categoryBreakdown = emptyList(),
        dailyScans = emptyList(),
        dailyThreats = emptyList()
    ),
    val insights: List<ThreatInsight> = emptyList(),
    val blockedDomains: Set<String> = emptySet(),
    val isListenerGranted: Boolean = false,
    val isPostNotificationsGranted: Boolean = true,
    val isScanning: Boolean = false
)

@HiltViewModel
class SecurityDashboardViewModel @Inject constructor(
    private val scanRepository: ScanRepository,
    private val protectedAppRepository: ProtectedAppRepository,
    private val blockedDomainRepository: BlockedDomainRepository,
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository,
    private val analyzeLinkUseCase: AnalyzeLinkUseCase,
    private val computeThreatAnalytics: ComputeThreatAnalyticsUseCase,
    private val generateInsights: GenerateInsightsUseCase
) : ViewModel() {

    private val _listenerGranted = MutableStateFlow(false)
    private val _postNotifGranted = MutableStateFlow(true)
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    val uiState: StateFlow<DashboardUiState> = combine(
        scanRepository.observeAllScans(),
        protectedAppRepository.observeProtectedApps(),
        preferencesRepository.preferencesFlow,
        blockedDomainRepository.observeBlockedDomains(),
        combine(_listenerGranted, _postNotifGranted, _isScanning) { l, p, s -> Triple(l, p, s) }
    ) { scans, apps, prefs, blocked, statusTriple ->
        val (listenerOk, postOk, scanning) = statusTriple
        DashboardUiState(
            allScans = scans,
            protectedApps = apps,
            preferences = prefs,
            analytics = computeThreatAnalytics(scans),
            insights = generateInsights(scans, apps, prefs.sensitivityMode, listenerOk),
            blockedDomains = blocked,
            isListenerGranted = listenerOk,
            isPostNotificationsGranted = postOk,
            isScanning = scanning
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    init {
        viewModelScope.launch {
            protectedAppRepository.ensureDefaultsSeeded()
            scanRepository.seedDemoDataIfEmpty()
        }
    }

    fun refreshPermissions(context: Context) {
        _listenerGranted.value = NotificationPermissionUtils.isNotificationListenerEnabled(context)
        _postNotifGranted.value = NotificationPermissionUtils.hasPostNotificationsPermission(context)
    }

    fun toggleMonitoring(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setMonitoringEnabled(enabled)
        }
    }

    fun toggleInstantAlerts(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setInstantPopupAlerts(enabled)
        }
    }

    fun toggleAutoBlock(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoBlockHighRisk(enabled)
        }
    }

    fun setSensitivityMode(mode: SensitivityMode) {
        viewModelScope.launch {
            preferencesRepository.setSensitivityMode(mode)
        }
    }

    fun toggleAppProtection(appType: SupportedAppType, enabled: Boolean) {
        viewModelScope.launch {
            protectedAppRepository.setAppEnabled(appType, enabled)
        }
    }

    fun toggleBlockScan(scan: ScanRecord) {
        viewModelScope.launch {
            val newState = !scan.isBlocked
            scanRepository.updateBlockedState(scan.id, newState)
            if (newState) {
                blockedDomainRepository.blockDomain(scan.domain, scan.threatCategory.displayName)
            } else {
                blockedDomainRepository.unblockDomain(scan.domain)
            }
        }
    }

    fun deleteScan(scanId: Long) {
        viewModelScope.launch {
            scanRepository.deleteScan(scanId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            scanRepository.clearAllScans()
        }
    }

    fun simulateIncomingScan(
        appType: SupportedAppType,
        onResult: (ScanRecord) -> Unit
    ) {
        val samplePool = mapOf(
            SupportedAppType.WHATSAPP to Pair(
                "http://whatsapp-prize-winner-claim.xyz/verify?otp=now",
                "Forward to 10 friends! Claim your cash prize and verify OTP immediately."
            ),
            SupportedAppType.INSTAGRAM to Pair(
                "https://instagram-verify-account-help.top/login",
                "Your Instagram account will be suspended in 24hours. Confirm password."
            ),
            SupportedAppType.FACEBOOK to Pair(
                "https://tinyurl.com/fb-account-unlock-reward",
                "Alert: Unusual login on Facebook. Unlock your account now."
            ),
            SupportedAppType.X_TWITTER to Pair(
                "https://t.co/crypto-airdrop-bonus-claim",
                "Official giveaway! Connect wallet to claim free crypto airdrop."
            ),
            SupportedAppType.LINKEDIN to Pair(
                "https://linkedin-careers-hr-portal.work/signin",
                "Urgent interview invitation. Sign in to view compensation package."
            ),
            SupportedAppType.SMS to Pair(
                "http://hdfc-kyc-update-alert.click/verify-pin",
                "Bank Alert: Your HDFC KYC is locked. Update PIN immediately to avoid block."
            )
        )
        val (url, msg) = samplePool[appType] ?: samplePool.getValue(SupportedAppType.WHATSAPP)
        viewModelScope.launch {
            _isScanning.value = true
            val result = analyzeLinkUseCase(
                rawUrl = url,
                sourceApp = appType,
                messageContext = msg,
                persist = true,
                isSimulated = true
            )
            _isScanning.value = false
            onResult(result)
        }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}
