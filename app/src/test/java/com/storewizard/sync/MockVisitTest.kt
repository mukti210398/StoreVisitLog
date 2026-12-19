package com.storewizard.sync

import com.storewizard.data.*
import com.storewizard.domain.SyncStatus
import com.storewizard.domain.VisitOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class MockVisitTest {
    private class MemoryDao : VisitDao {
        val rows = MutableStateFlow(emptyList<VisitEntity>())
        override fun observeBetween(start: Long, end: Long) = rows
        override suspend fun lastSequence() = rows.value.maxOfOrNull { it.sequenceNumber } ?: 0L
        override suspend fun insert(visit: VisitEntity) {
            rows.value += visit
        }
        override suspend fun get(id: String) = rows.value.find { it.id == id }
        override suspend fun pendingIds() = rows.value.filter { it.syncStatus == "PENDING" }.map { it.id }
        override suspend fun updateStatus(id: String, status: String) {
            rows.value = rows.value.map { if (it.id == id) it.copy(syncStatus = status) else it }
        }
        override suspend fun requestRetry(id: String): Int {
            if (get(id)?.syncStatus != "FAILED") return 0
            rows.value = rows.value.map {
                if (it.id == id) it.copy(retried = true, syncStatus = "PENDING") else it
            }
            return 1
        }
    }

    private val dao = MemoryDao()
    private val repository = RoomVisitRepository(dao, object : VisitApi {
        override suspend fun upload(id: String, body: VisitRequest): retrofit2.Response<Void> =
            error("Demo sync must never call Retrofit")
    })
    private fun worker() = SyncVisit(repository, MockVisitApi(dao))
    private suspend fun save() = repository.save("Shop", VisitOutcome.INTERESTED, "")

    @Test fun insertionOrderSurvivesReorderedWorkersAndRecreation() = runBlocking {
        val ids = List(5) { save() }
        ids.reversed().forEach { worker().execute(it, 0) }
        val statuses = ids.map { repository.get(it)?.syncStatus }
        assertEquals(listOf(SyncStatus.SYNCED, SyncStatus.FAILED, SyncStatus.SYNCED,
            SyncStatus.FAILED, SyncStatus.SYNCED), statuses)
        ids.forEach { worker().execute(it, 0) }
        assertEquals(statuses, ids.map { repository.get(it)?.syncStatus })
    }

    @Test fun retryUpdatesOnlyFailedRowAndPreservesSnapshotsAndNextSlot() = runBlocking {
        val visits = repository.observeBetween(0, Long.MAX_VALUE)
        val first = save()
        val second = save()
        assertEquals(SyncResult.FAILED, worker().execute(second, 0))
        val before = visits.first()
        assertFalse(repository.requestRetry(first))
        assertTrue(repository.requestRetry(second))
        assertFalse(repository.requestRetry(second))
        assertEquals(SyncStatus.PENDING, visits.first().last().syncStatus)
        assertEquals(SyncResult.SUCCESS, worker().execute(second, 0))
        assertFalse(repository.requestRetry(second))
        assertEquals(SyncStatus.FAILED, before.last().syncStatus)
        assertEquals(SyncStatus.SYNCED, visits.first().last().syncStatus)
        assertEquals(before.first(), visits.first().first())
        assertEquals(SyncResult.SUCCESS, worker().execute(save(), 0))
        assertEquals(SyncResult.FAILED, worker().execute(save(), 0))
    }
}
