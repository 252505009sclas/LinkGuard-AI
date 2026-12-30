package com.example.linkguard.data.repository

import com.example.linkguard.data.datasource.DemoSeedData
import com.example.linkguard.data.local.BlockedDomainDao
import com.example.linkguard.data.local.BlockedDomainEntity
import com.example.linkguard.data.local.ProtectedAppDao
import com.example.linkguard.data.local.ProtectedAppEntity
import com.example.linkguard.data.local.ScanDao
import com.example.linkguard.data.local.UserDao
import com.example.linkguard.data.local.UserEntity
import com.example.linkguard.data.local.UserPreferencesDataStore
import com.example.linkguard.data.mapper.ScanMappers
import com.example.linkguard.data.mapper.UserMappers
import com.example.linkguard.data.remote.ThreatIntelApiService
import com.example.linkguard.domain.model.ProtectedApp
import com.example.linkguard.domain.model.ProtectionPreferences
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.model.UserProfile
import com.example.linkguard.domain.repository.AuthRepository
import com.example.linkguard.domain.repository.BlockedDomainRepository
import com.example.linkguard.domain.repository.PreferencesRepository
import com.example.linkguard.domain.repository.ProtectedAppRepository
import com.example.linkguard.domain.repository.ScanRepository
import com.example.linkguard.domain.repository.ThreatIntelRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScanRepositoryImpl @Inject constructor(
    private val scanDao: ScanDao,
    private val gson: Gson,
    private val demoSeedData: DemoSeedData
) : ScanRepository {

    override fun observeAllScans(): Flow<List<ScanRecord>> =
        scanDao.observeAll().map { list -> list.map { ScanMappers.toDomain(it, gson) } }

    override fun observeRecentScans(limit: Int): Flow<List<ScanRecord>> =
        scanDao.observeRecent(limit).map { list -> list.map { ScanMappers.toDomain(it, gson) } }

    override fun observeScansByApp(appId: String): Flow<List<ScanRecord>> =
        scanDao.observeByApp(appId).map { list -> list.map { ScanMappers.toDomain(it, gson) } }

    override fun observeScansByLevel(level: RiskLevel): Flow<List<ScanRecord>> =
        scanDao.observeByLevel(level.name).map { list -> list.map { ScanMappers.toDomain(it, gson) } }

    override suspend fun getScanById(id: Long): ScanRecord? =
        scanDao.getById(id)?.let { ScanMappers.toDomain(it, gson) }

    override suspend fun insertScan(record: ScanRecord): Long =
        scanDao.insert(ScanMappers.toEntity(record, gson))

    override suspend fun updateBlockedState(id: Long, blocked: Boolean) =
        scanDao.updateBlocked(id, blocked)

    override suspend fun updateDismissedState(id: Long, dismissed: Boolean) =
        scanDao.updateDismissed(id, dismissed)

    override suspend fun deleteScan(id: Long) =
        scanDao.deleteById(id)

    override suspend fun clearAllScans() =
        scanDao.clearAll()

    override suspend fun seedDemoDataIfEmpty() {
        if (scanDao.count() == 0) {
            val entities = demoSeedData.buildInitialScans().map { ScanMappers.toEntity(it, gson) }
            scanDao.insertAll(entities)
        }
    }
}

@Singleton
class ProtectedAppRepositoryImpl @Inject constructor(
    private val protectedAppDao: ProtectedAppDao,
    private val scanDao: ScanDao
) : ProtectedAppRepository {

    override fun observeProtectedApps(): Flow<List<ProtectedApp>> =
        combine(
            protectedAppDao.observeAll(),
            scanDao.observeAll()
        ) { appEntities, scans ->
            val enabledMap = appEntities.associateBy({ it.appId }, { it.isEnabled })
            SupportedAppType.entries.map { appType ->
                val appScans = scans.filter { it.sourceAppId == appType.id }
                ProtectedApp(
                    appType = appType,
                    isEnabled = enabledMap[appType.id] ?: true,
                    totalScanned = appScans.size,
                    threatsBlocked = appScans.count { it.riskLevel != RiskLevel.SAFE.name && it.isBlocked }
                )
            }
        }

    override suspend fun isAppEnabled(appType: SupportedAppType): Boolean {
        return protectedAppDao.getById(appType.id)?.isEnabled ?: true
    }

    override suspend fun setAppEnabled(appType: SupportedAppType, enabled: Boolean) {
        protectedAppDao.upsert(
            ProtectedAppEntity(
                appId = appType.id,
                isEnabled = enabled,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun ensureDefaultsSeeded() {
        if (protectedAppDao.count() == 0) {
            val now = System.currentTimeMillis()
            val defaults = SupportedAppType.entries.map {
                ProtectedAppEntity(appId = it.id, isEnabled = true, updatedAt = now)
            }
            protectedAppDao.insertAllIgnore(defaults)
        }
    }
}

@Singleton
class BlockedDomainRepositoryImpl @Inject constructor(
    private val dao: BlockedDomainDao
) : BlockedDomainRepository {
    override fun observeBlockedDomains(): Flow<Set<String>> =
        dao.observeDomains().map { it.toSet() }

    override suspend fun isDomainBlocked(domain: String): Boolean =
        dao.exists(domain.lowercase())

    override suspend fun blockDomain(domain: String, reason: String) {
        dao.insert(
            BlockedDomainEntity(
                domain = domain.lowercase(),
                reason = reason,
                blockedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun unblockDomain(domain: String) {
        dao.delete(domain.lowercase())
    }
}

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : PreferencesRepository {
    override val preferencesFlow: Flow<ProtectionPreferences> = dataStore.preferencesFlow
    override suspend fun setOnboardingComplete(complete: Boolean) = dataStore.setOnboardingComplete(complete)
    override suspend fun setSetupComplete(complete: Boolean) = dataStore.setSetupComplete(complete)
    override suspend fun setMonitoringEnabled(enabled: Boolean) = dataStore.setMonitoringEnabled(enabled)
    override suspend fun setInstantPopupAlerts(enabled: Boolean) = dataStore.setInstantPopupAlerts(enabled)
    override suspend fun setAutoBlockHighRisk(enabled: Boolean) = dataStore.setAutoBlockHighRisk(enabled)
    override suspend fun setSensitivityMode(mode: SensitivityMode) = dataStore.setSensitivityMode(mode)
    override suspend fun setActiveUser(email: String?, name: String?) = dataStore.setActiveUser(email, name)
    override suspend fun clearSession() = dataStore.clearSession()
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val preferencesDataStore: UserPreferencesDataStore
) : AuthRepository {

    override suspend fun register(fullName: String, email: String, password: String): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase()
        val cleanName = fullName.trim()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Enter your full name."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (userDao.getByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val entity = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            passwordHash = hash,
            passwordSalt = salt,
            planName = "LinkGuard Shield",
            createdAt = System.currentTimeMillis()
        )
        val id = userDao.insert(entity)
        preferencesDataStore.setActiveUser(cleanEmail, cleanName)
        return Result.success(UserMappers.toDomain(entity.copy(id = id)))
    }

    override suspend fun login(email: String, password: String): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and password are required."))
        }
        val existing = userDao.getByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail. Please create one first."))
        val expectedHash = hashPassword(password, existing.passwordSalt)
        if (expectedHash != existing.passwordHash) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        preferencesDataStore.setActiveUser(existing.email, existing.fullName)
        return Result.success(UserMappers.toDomain(existing))
    }

    override suspend fun requestPasswordRecovery(email: String): Result<String> {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        // Always generate a local verification code for offline demo recovery flow
        val code = (100000 + SecureRandom().nextInt(899999)).toString()
        return Result.success(code)
    }

    override suspend fun resetPassword(email: String, newPassword: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val user = userDao.getByEmail(cleanEmail)
        if (user != null) {
            val salt = generateSalt()
            val hash = hashPassword(newPassword, salt)
            userDao.updatePassword(cleanEmail, hash, salt)
        }
        return Result.success(Unit)
    }

    override suspend fun getActiveUser(): UserProfile? {
        val prefs = preferencesDataStore.preferencesFlow.first()
        val email = prefs.activeUserEmail ?: return null
        val dbUser = userDao.getByEmail(email)
        return if (dbUser != null) {
            UserMappers.toDomain(dbUser)
        } else {
            UserProfile(
                fullName = prefs.activeUserName ?: "LinkGuard User",
                email = email
            )
        }
    }

    override suspend fun logout() {
        preferencesDataStore.clearSession()
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashed = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(hashed)
    }
}

@Singleton
class ThreatIntelRepositoryImpl @Inject constructor(
    private val apiService: ThreatIntelApiService
) : ThreatIntelRepository {
    override suspend fun checkDomainReputation(domain: String): Result<Int?> {
        return try {
            val response = apiService.checkDomainReputation(domain)
            Result.success(response.riskScore)
        } catch (_: Exception) {
            // Gracefully fall back to the local deterministic AI engine when offline
            Result.success(null)
        }
    }
}
