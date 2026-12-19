package com.storewizard.sync

import com.storewizard.domain.SyncStatus
import com.storewizard.domain.VisitRepository
import kotlinx.coroutines.CancellationException
import java.io.IOException

enum class SyncResult { SUCCESS, RETRY, FAILED }

class SyncVisit(private val repository: VisitRepository, private val api: VisitApi) {
    suspend fun execute(id: String, attempt: Int): SyncResult {
        val visit = repository.get(id) ?: return SyncResult.SUCCESS
        if (visit.syncStatus != SyncStatus.PENDING) return SyncResult.SUCCESS
        val uploaded = try {
            api.upload(visit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            false
        }
        if (uploaded) {
            repository.updateStatus(id, SyncStatus.SYNCED)
            return SyncResult.SUCCESS
        }
        if (attempt == 0) return SyncResult.RETRY
        repository.updateStatus(id, SyncStatus.FAILED)
        return SyncResult.FAILED
    }
}
