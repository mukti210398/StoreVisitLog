package com.storewizard.presentation

import androidx.lifecycle.*
import com.storewizard.sync.SyncScheduler
import javax.inject.Inject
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
class VisitsViewModel @Inject constructor(
    private val repository: VisitRepository,
    private val scheduler: SyncScheduler
) : ViewModel() {
    private val refresh = MutableStateFlow(0)
    val state = refresh.flatMapLatest {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        repository.observeBetween(today.atStartOfDay(zone).toInstant().toEpochMilli(),
            today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
            .map<List<Visit>, VisitsState> { VisitsState.Ready(it) }
            .onStart { emit(VisitsState.Loading) }
            .catch { emit(VisitsState.Error) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VisitsState.Loading)

    fun reload() { refresh.value++ }
    fun retry(id: String) = viewModelScope.launch {
        if (repository.requestRetry(id)) scheduler.enqueue(id, manual = true)
    }
}

enum class SaveState { IDLE, SAVING, SAVED, ERROR }

class LogVisitViewModel @Inject constructor(
    private val repository: VisitRepository,
    private val scheduler: SyncScheduler
) : ViewModel() {
    private val _state = MutableStateFlow(SaveState.IDLE)
    val state = _state.asStateFlow()

    fun save(name: String, outcome: VisitOutcome, note: String) {
        if (name.isBlank() || state.value == SaveState.SAVING || state.value == SaveState.SAVED) return
        _state.value = SaveState.SAVING
        viewModelScope.launch {
            try {
                val id = repository.save(name, outcome, note)
                scheduler.enqueue(id)
                _state.value = SaveState.SAVED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = SaveState.ERROR
            }
        }
    }

    fun acknowledgeSave() {
        _state.compareAndSet(SaveState.SAVED, SaveState.IDLE)
    }
}
