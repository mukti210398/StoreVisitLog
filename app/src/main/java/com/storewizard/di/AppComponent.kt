package com.storewizard.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.storewizard.StoreWizardApp
import com.storewizard.data.*
import com.storewizard.domain.VisitRepository
import com.storewizard.presentation.VisitViewModelFactory
import com.storewizard.sync.VisitSyncWorker
import com.storewizard.sync.VisitUploader
import dagger.Binds
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class, NetworkModule::class])
interface AppComponent {
    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): AppComponent
    }

    fun inject(app: StoreWizardApp)
    fun inject(worker: VisitSyncWorker)
    fun viewModelFactory(): ViewModelProvider.Factory
}

@Module
interface AppModule {
    @Binds fun repository(repository: RoomVisitRepository): VisitRepository
    @Binds fun uploader(mock: MockVisitApi): VisitUploader
    @Binds fun factory(factory: VisitViewModelFactory): ViewModelProvider.Factory

    companion object {
        @Provides @Singleton
        fun database(context: Context): VisitDatabase =
            Room.databaseBuilder(context, VisitDatabase::class.java, "store-wizard.db")
                .addMigrations(migration1To2).build()

        @Provides @Singleton
        fun dao(database: VisitDatabase): VisitDao = database.visitDao()
    }
}
