package com.storewizard.data

import com.storewizard.domain.Visit
import com.storewizard.sync.VisitUploader
import javax.inject.Inject

class MockVisitApi @Inject constructor(private val dao: VisitDao) : VisitUploader {
    override val retryOnFailure = false

    override suspend fun upload(visit: Visit): Boolean {
        val row = dao.get(visit.id) ?: return false
        // Migrated visits have no sequence and do not consume a demo slot.
        return row.retried || row.sequenceNumber == 0L || row.sequenceNumber % 2 == 1L
    }
}
