package com.storewizard

import android.app.Application
import com.storewizard.di.AppComponent
import com.storewizard.di.DaggerAppComponent
import com.storewizard.domain.VisitRepository
import com.storewizard.sync.SyncScheduler
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StoreWizardApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var component: AppComponent
        private set
    @Inject lateinit var repository: VisitRepository
    @Inject lateinit var scheduler: SyncScheduler

    override fun onCreate() {
        super.onCreate()
        component = DaggerAppComponent.factory().create(this)
        component.inject(this)
        scope.launch { repository.pendingIds().forEach { scheduler.enqueue(it) } }
    }
}
