package com.storewizard.domain

enum class VisitOutcome { INTERESTED, FOLLOW_UP, NOT_INTERESTED, SHOP_CLOSED }
enum class SyncStatus { PENDING, FAILED, SYNCED }

data class Visit(
    val id: String,
    val shopName: String,
    val outcome: VisitOutcome,
    val note: String,
    val createdAt: Long,
    val syncStatus: SyncStatus
)

interface VisitRepository {
    fun observeBetween(start: Long, end: Long): kotlinx.coroutines.flow.Flow<List<Visit>>
    suspend fun save(shopName: String, outcome: VisitOutcome, note: String): String
    suspend fun get(id: String): Visit?
    suspend fun updateStatus(id: String, status: SyncStatus)
    suspend fun requestRetry(id: String): Boolean
    suspend fun pendingIds(): List<String>
}
