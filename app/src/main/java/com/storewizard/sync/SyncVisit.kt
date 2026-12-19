package com.storewizard.sync

import com.storewizard.domain.SyncStatus
import com.storewizard.domain.VisitRepository
import kotlinx.coroutines.CancellationException
import java.io.IOException
import javax.inject.Inject

enum class SyncResult { SUCCESS, RETRY, FAILED }

class SyncVisit @Inject constructor(private val repository: VisitRepository, private val uploader: VisitUploader) {
    suspend fun execute(id: String, attempt: Int): SyncResult {
        val visit = repository.get(id) ?: return SyncResult.SUCCESS
        if (visit.syncStatus != SyncStatus.PENDING) return SyncResult.SUCCESS
        val uploaded = try {
            uploader.upload(visit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            false
        }
        if (uploaded) {
            repository.updateStatus(id, SyncStatus.SYNCED)
            return SyncResult.SUCCESS
        }
        if (uploader.retryOnFailure && attempt == 0) return SyncResult.RETRY
        repository.updateStatus(id, SyncStatus.FAILED)
        return SyncResult.FAILED
    }
}
