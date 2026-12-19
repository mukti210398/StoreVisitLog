package com.storewizard.sync

import android.content.Context
import androidx.work.*
import com.storewizard.StoreWizardApp
import java.util.concurrent.TimeUnit

class VisitSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val id = inputData.getString("visitId") ?: return Result.failure()
        val app = applicationContext as StoreWizardApp
        return when (app.syncVisit.execute(id, runAttemptCount)) {
            SyncResult.SUCCESS -> Result.success()
            SyncResult.RETRY -> Result.retry()
            SyncResult.FAILED -> Result.failure()
        }
    }
}

class SyncScheduler(private val context: Context) {
    fun enqueue(id: String, manual: Boolean = false) {
        val request = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setInputData(workDataOf("visitId" to id))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()
        val policy = if (manual) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
        WorkManager.getInstance(context).enqueueUniqueWork("visit-$id", policy, request)
    }
}
