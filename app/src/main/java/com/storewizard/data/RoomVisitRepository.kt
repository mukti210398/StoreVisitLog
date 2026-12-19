package com.storewizard.data

import com.storewizard.domain.*
import kotlinx.coroutines.flow.map
import java.util.UUID

class RoomVisitRepository(private val dao: VisitDao) : VisitRepository {
    override fun observeBetween(start: Long, end: Long) =
        dao.observeBetween(start, end).map { rows -> rows.map { it.toDomain() } }

    override suspend fun save(shopName: String, outcome: VisitOutcome, note: String): String {
        val id = UUID.randomUUID().toString()
        dao.insert(VisitEntity(id, shopName.trim(), outcome.name, note.trim(),
            System.currentTimeMillis(), SyncStatus.PENDING.name))
        return id
    }

    override suspend fun get(id: String) = dao.get(id)?.toDomain()
    override suspend fun updateStatus(id: String, status: SyncStatus) =
        dao.updateStatus(id, status.name)
    override suspend fun pendingIds() = dao.pendingIds()
}
