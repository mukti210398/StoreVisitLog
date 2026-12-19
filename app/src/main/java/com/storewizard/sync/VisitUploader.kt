package com.storewizard.sync

import com.storewizard.domain.Visit
import com.storewizard.domain.VisitOutcome

data class VisitRequest(
    val id: String,
    val shopName: String,
    val outcome: VisitOutcome,
    val note: String,
    val createdAt: Long
)

interface VisitUploader {
    val retryOnFailure: Boolean get() = true
    suspend fun upload(visit: Visit): Boolean
}
