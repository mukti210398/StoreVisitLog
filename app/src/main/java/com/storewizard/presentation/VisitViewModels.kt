package com.storewizard.presentation

import android.app.Application
import androidx.lifecycle.*
import com.storewizard.StoreWizardApp
import com.storewizard.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

sealed interface VisitsState {
    object Loading : VisitsState
    object Error : VisitsState
    data class Ready(val visits: List<Visit>) : VisitsState
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class VisitsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as StoreWizardApp
    private val refresh = MutableStateFlow(0)
    val state = refresh.flatMapLatest {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        app.repository.observeBetween(today.atStartOfDay(zone).toInstant().toEpochMilli(),
            today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
            .map<List<Visit>, VisitsState> { VisitsState.Ready(it) }
            .onStart { emit(VisitsState.Loading) }
            .catch { emit(VisitsState.Error) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VisitsState.Loading)

    fun reload() { refresh.value++ }
    fun retry(id: String) = viewModelScope.launch {
        app.repository.updateStatus(id, SyncStatus.PENDING)
        app.scheduler.enqueue(id, manual = true)
    }
}

class LogVisitViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as StoreWizardApp
    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()
    suspend fun save(name: String, outcome: VisitOutcome, note: String): Boolean {
        if (name.isBlank() || _saving.value) return false
        _saving.value = true
        return try {
            val id = app.repository.save(name, outcome, note)
            app.scheduler.enqueue(id)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        } finally {
            _saving.value = false
        }
    }
}
