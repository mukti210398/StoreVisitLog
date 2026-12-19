package com.storewizard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class VisitViewModelFactory @Inject constructor(
    private val visits: Provider<VisitsViewModel>,
    private val logVisit: Provider<LogVisitViewModel>
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val model = when (modelClass) {
            VisitsViewModel::class.java -> visits.get()
            LogVisitViewModel::class.java -> logVisit.get()
            else -> error("Unknown ViewModel: $modelClass")
        }
        return modelClass.cast(model)!!
    }
}
