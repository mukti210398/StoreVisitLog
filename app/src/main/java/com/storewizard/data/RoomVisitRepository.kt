package com.storewizard.data

import com.storewizard.domain.*
import kotlinx.coroutines.flow.map
import com.storewizard.sync.VisitApi
import com.storewizard.sync.VisitRequest
import com.storewizard.sync.VisitUploader
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomVisitRepository @Inject constructor(
    private val dao: VisitDao,
    private val api: VisitApi
) : VisitRepository, VisitUploader {
    override suspend fun upload(visit: Visit): Boolean = with(visit) {
        api.upload(id, VisitRequest(id, shopName, outcome, note, createdAt)).isSuccessful
    }

    override fun observeBetween(start: Long, end: Long) =
        dao.observeBetween(start, end).map { rows -> rows.map { it.toDomain() } }

    override suspend fun save(shopName: String, outcome: VisitOutcome, note: String): String {
        val id = UUID.randomUUID().toString()
        dao.insertNext(VisitEntity(id, shopName.trim(), outcome.name, note.trim(),
            System.currentTimeMillis(), SyncStatus.PENDING.name))
        return id
    }

    override suspend fun get(id: String) = dao.get(id)?.toDomain()
    override suspend fun updateStatus(id: String, status: SyncStatus) =
        dao.updateStatus(id, status.name)
    override suspend fun requestRetry(id: String) = dao.requestRetry(id) == 1

    override suspend fun pendingIds() = dao.pendingIds()
}
