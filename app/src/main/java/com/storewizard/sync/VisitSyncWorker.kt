package com.storewizard.sync

import android.content.Context
import androidx.work.*
import com.storewizard.StoreWizardApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

class VisitSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    @Inject lateinit var syncVisit: SyncVisit

    override suspend fun doWork(): Result {
        val id = inputData.getString("visitId") ?: return Result.failure()
        (applicationContext as StoreWizardApp).component.inject(this)
        return when (syncVisit.execute(id, runAttemptCount)) {
            SyncResult.SUCCESS -> Result.success()
            SyncResult.RETRY -> Result.retry()
            SyncResult.FAILED -> Result.failure()
        }
    }
}

@Singleton
class SyncScheduler @Inject constructor(private val context: Context) {
    fun enqueue(id: String, manual: Boolean = false) {
        val request = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setInitialDelay(6, TimeUnit.SECONDS)
            .setInputData(workDataOf("visitId" to id))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()
        val policy = if (manual) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
        WorkManager.getInstance(context).enqueueUniqueWork("visit-$id", policy, request)
    }
}
