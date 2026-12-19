package com.storewizard

import android.app.Application
import androidx.room.Room
import com.storewizard.data.RoomVisitRepository
import com.storewizard.data.VisitDatabase
import com.storewizard.sync.HttpVisitApi
import com.storewizard.sync.SyncScheduler
import com.storewizard.sync.SyncVisit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StoreWizardApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database by lazy {
        Room.databaseBuilder(this, VisitDatabase::class.java, "store-wizard.db").build()
    }
    val repository by lazy { RoomVisitRepository(database.visitDao()) }
    val scheduler by lazy { SyncScheduler(this) }
    val syncVisit by lazy { SyncVisit(repository, HttpVisitApi()) }

    override fun onCreate() {
        super.onCreate()
        scope.launch { repository.pendingIds().forEach { scheduler.enqueue(it) } }
    }
}
