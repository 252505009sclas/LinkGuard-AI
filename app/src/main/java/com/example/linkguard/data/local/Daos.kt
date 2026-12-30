package com.example.linkguard.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM scan_records ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ScanRecordEntity>>

    @Query("SELECT * FROM scan_records ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ScanRecordEntity>>

    @Query("SELECT * FROM scan_records WHERE sourceAppId = :appId ORDER BY timestamp DESC")
    fun observeByApp(appId: String): Flow<List<ScanRecordEntity>>

    @Query("SELECT * FROM scan_records WHERE riskLevel = :level ORDER BY timestamp DESC")
    fun observeByLevel(level: String): Flow<List<ScanRecordEntity>>

    @Query("SELECT * FROM scan_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ScanRecordEntity?

    @Query("SELECT COUNT(*) FROM scan_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ScanRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ScanRecordEntity>)

    @Query("UPDATE scan_records SET isBlocked = :blocked WHERE id = :id")
    suspend fun updateBlocked(id: Long, blocked: Boolean)

    @Query("UPDATE scan_records SET isDismissed = :dismissed WHERE id = :id")
    suspend fun updateDismissed(id: Long, dismissed: Boolean)

    @Query("DELETE FROM scan_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM scan_records")
    suspend fun clearAll()
}

@Dao
interface ProtectedAppDao {
    @Query("SELECT * FROM protected_apps")
    fun observeAll(): Flow<List<ProtectedAppEntity>>

    @Query("SELECT * FROM protected_apps WHERE appId = :appId LIMIT 1")
    suspend fun getById(appId: String): ProtectedAppEntity?

    @Query("SELECT COUNT(*) FROM protected_apps")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ProtectedAppEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(entities: List<ProtectedAppEntity>)
}

@Dao
interface BlockedDomainDao {
    @Query("SELECT domain FROM blocked_domains ORDER BY blockedAt DESC")
    fun observeDomains(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM blocked_domains WHERE domain = :domain)")
    suspend fun exists(domain: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BlockedDomainEntity)

    @Query("DELETE FROM blocked_domains WHERE domain = :domain")
    suspend fun delete(domain: String)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("UPDATE users SET passwordHash = :hash, passwordSalt = :salt WHERE LOWER(email) = LOWER(:email)")
    suspend fun updatePassword(email: String, hash: String, salt: String)
}
