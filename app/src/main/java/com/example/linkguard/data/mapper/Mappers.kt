package com.example.linkguard.data.mapper

import com.example.linkguard.data.local.ScanRecordEntity
import com.example.linkguard.data.local.UserEntity
import com.example.linkguard.domain.model.RiskFactor
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.ThreatCategory
import com.example.linkguard.domain.model.UserProfile
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ScanMappers {
    private val factorListType = object : TypeToken<List<RiskFactor>>() {}.type

    fun toDomain(entity: ScanRecordEntity, gson: Gson): ScanRecord {
        val factors: List<RiskFactor> = try {
            gson.fromJson(entity.factorsJson, factorListType) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        val level = RiskLevel.entries.firstOrNull { it.name == entity.riskLevel } ?: RiskLevel.SAFE
        val category = ThreatCategory.entries.firstOrNull { it.name == entity.threatCategory }
            ?: ThreatCategory.NONE
        return ScanRecord(
            id = entity.id,
            url = entity.url,
            defangedUrl = entity.defangedUrl,
            domain = entity.domain,
            sourceAppId = entity.sourceAppId,
            sourceAppName = entity.sourceAppName,
            messagePreview = entity.messagePreview,
            riskScore = entity.riskScore,
            riskLevel = level,
            threatCategory = category,
            summary = entity.summary,
            recommendation = entity.recommendation,
            factors = factors,
            isBlocked = entity.isBlocked,
            isDismissed = entity.isDismissed,
            isSimulated = entity.isSimulated,
            timestamp = entity.timestamp
        )
    }

    fun toEntity(domain: ScanRecord, gson: Gson): ScanRecordEntity {
        return ScanRecordEntity(
            id = domain.id,
            url = domain.url,
            defangedUrl = domain.defangedUrl,
            domain = domain.domain,
            sourceAppId = domain.sourceAppId,
            sourceAppName = domain.sourceAppName,
            messagePreview = domain.messagePreview,
            riskScore = domain.riskScore,
            riskLevel = domain.riskLevel.name,
            threatCategory = domain.threatCategory.name,
            summary = domain.summary,
            recommendation = domain.recommendation,
            factorsJson = gson.toJson(domain.factors),
            isBlocked = domain.isBlocked,
            isDismissed = domain.isDismissed,
            isSimulated = domain.isSimulated,
            timestamp = domain.timestamp
        )
    }
}

object UserMappers {
    fun toDomain(entity: UserEntity): UserProfile = UserProfile(
        id = entity.id,
        fullName = entity.fullName,
        email = entity.email,
        planName = entity.planName,
        createdAt = entity.createdAt
    )
}
