package com.example.linkguard.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val url: String,
    val defangedUrl: String,
    val domain: String,
    val sourceAppId: String,
    val sourceAppName: String,
    val messagePreview: String,
    val riskScore: Int,
    val riskLevel: String,
    val threatCategory: String,
    val summary: String,
    val recommendation: String,
    val factorsJson: String,
    val isBlocked: Boolean,
    val isDismissed: Boolean,
    val isSimulated: Boolean,
    val timestamp: Long
)

@Entity(tableName = "protected_apps")
data class ProtectedAppEntity(
    @PrimaryKey val appId: String,
    val isEnabled: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "blocked_domains")
data class BlockedDomainEntity(
    @PrimaryKey val domain: String,
    val reason: String,
    val blockedAt: Long
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val planName: String,
    val createdAt: Long
)
