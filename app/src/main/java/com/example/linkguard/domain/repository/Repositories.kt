package com.example.linkguard.domain.repository

import com.example.linkguard.domain.model.ProtectedApp
import com.example.linkguard.domain.model.ProtectionPreferences
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ScanRepository {
    fun observeAllScans(): Flow<List<ScanRecord>>
    fun observeRecentScans(limit: Int): Flow<List<ScanRecord>>
    fun observeScansByApp(appId: String): Flow<List<ScanRecord>>
    fun observeScansByLevel(level: RiskLevel): Flow<List<ScanRecord>>
    suspend fun getScanById(id: Long): ScanRecord?
    suspend fun insertScan(record: ScanRecord): Long
    suspend fun updateBlockedState(id: Long, blocked: Boolean)
    suspend fun updateDismissedState(id: Long, dismissed: Boolean)
    suspend fun deleteScan(id: Long)
    suspend fun clearAllScans()
    suspend fun seedDemoDataIfEmpty()
}

interface ProtectedAppRepository {
    fun observeProtectedApps(): Flow<List<ProtectedApp>>
    suspend fun isAppEnabled(appType: SupportedAppType): Boolean
    suspend fun setAppEnabled(appType: SupportedAppType, enabled: Boolean)
    suspend fun ensureDefaultsSeeded()
}

interface BlockedDomainRepository {
    fun observeBlockedDomains(): Flow<Set<String>>
    suspend fun isDomainBlocked(domain: String): Boolean
    suspend fun blockDomain(domain: String, reason: String)
    suspend fun unblockDomain(domain: String)
}

interface PreferencesRepository {
    val preferencesFlow: Flow<ProtectionPreferences>
    suspend fun setOnboardingComplete(complete: Boolean)
    suspend fun setSetupComplete(complete: Boolean)
    suspend fun setMonitoringEnabled(enabled: Boolean)
    suspend fun setInstantPopupAlerts(enabled: Boolean)
    suspend fun setAutoBlockHighRisk(enabled: Boolean)
    suspend fun setSensitivityMode(mode: SensitivityMode)
    suspend fun setActiveUser(email: String?, name: String?)
    suspend fun clearSession()
}

interface AuthRepository {
    suspend fun register(fullName: String, email: String, password: String): Result<UserProfile>
    suspend fun login(email: String, password: String): Result<UserProfile>
    suspend fun requestPasswordRecovery(email: String): Result<String>
    suspend fun resetPassword(email: String, newPassword: String): Result<Unit>
    suspend fun getActiveUser(): UserProfile?
    suspend fun logout()
}

interface ThreatIntelRepository {
    suspend fun checkDomainReputation(domain: String): Result<Int?>
}
