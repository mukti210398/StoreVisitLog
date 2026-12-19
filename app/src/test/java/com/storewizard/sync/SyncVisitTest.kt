package com.storewizard.sync

import com.storewizard.domain.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncVisitTest {
    private class Repository : VisitRepository {
        val visits = mutableMapOf(
            "a" to Visit("a", "Shop A", VisitOutcome.INTERESTED, "", 1, SyncStatus.PENDING),
            "b" to Visit("b", "Shop B", VisitOutcome.FOLLOW_UP, "", 2, SyncStatus.PENDING)
        )
        override fun observeBetween(start: Long, end: Long) = flowOf(visits.values.toList())
        override suspend fun save(shopName: String, outcome: VisitOutcome, note: String) = error("unused")
        override suspend fun get(id: String) = visits[id]
        override suspend fun updateStatus(id: String, status: SyncStatus) {
            visits[id] = visits.getValue(id).copy(syncStatus = status)
        }
        override suspend fun requestRetry(id: String): Boolean = error("unused")
        override suspend fun pendingIds() = visits.filterValues { it.syncStatus == SyncStatus.PENDING }.keys.toList()
    }

    @Test fun failedVisitDoesNotBlockAnotherVisit() = runBlocking {
        val repository = Repository()
        val sync = SyncVisit(repository, object : VisitUploader {
            override suspend fun upload(visit: Visit) = visit.id == "b"
        })
        assertEquals(SyncResult.RETRY, sync.execute("a", 0))
        assertEquals(SyncStatus.PENDING, repository.get("a")?.syncStatus)
        assertEquals(SyncResult.FAILED, sync.execute("a", 1))
        assertEquals(SyncStatus.FAILED, repository.get("a")?.syncStatus)
        assertEquals(SyncResult.SUCCESS, sync.execute("b", 0))
        assertEquals(SyncStatus.SYNCED, repository.get("b")?.syncStatus)
    }

    @Test fun successfulRetryMarksVisitSynced() = runBlocking {
        val repository = Repository()
        val sync = SyncVisit(repository, object : VisitUploader {
            override suspend fun upload(visit: Visit) = true
        })
        assertEquals(SyncResult.SUCCESS, sync.execute("a", 0))
        assertEquals(SyncStatus.SYNCED, repository.get("a")?.syncStatus)
    }
}
