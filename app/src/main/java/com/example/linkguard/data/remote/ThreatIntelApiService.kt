package com.example.linkguard.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

data class ReputationResponseDto(
    val domain: String,
    val riskScore: Int?,
    val category: String?,
    val source: String?
)

interface ThreatIntelApiService {
    @GET("reputation")
    suspend fun checkDomainReputation(
        @Query("domain") domain: String
    ): ReputationResponseDto
}
