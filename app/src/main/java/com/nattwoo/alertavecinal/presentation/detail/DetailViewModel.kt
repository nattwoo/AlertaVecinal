package com.nattwoo.alertavecinal.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nattwoo.alertavecinal.domain.usecase.ConfirmIncidentUseCase
import com.nattwoo.alertavecinal.domain.usecase.DeleteReportUseCase
import com.nattwoo.alertavecinal.domain.usecase.GetIncidentDetailUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObserveSessionUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateIncidentStatusUseCase
import com.nattwoo.alertavecinal.presentation.navigation.Routes
import com.nattwoo.alertavecinal.presentation.util.label
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getIncidentDetail: GetIncidentDetailUseCase,
    observeSession: ObserveSessionUseCase,
    private val confirmIncident: ConfirmIncidentUseCase,
    private val updateIncidentStatus: UpdateIncidentStatusUseCase,
    private val deleteReport: DeleteReportUseCase,
) : ViewModel() {

    private val incidentId: String = checkNotNull(savedStateHandle[Routes.ARG_INCIDENT_ID])
    private val isWorking = MutableStateFlow(false)

    private val _events = Channel<DetailUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Da tiempo a que llegue el documento de Firestore antes de decir "no encontrado". */
    private val waitedForRemote = flow {
        emit(false)
        delay(4_000)
        emit(true)
    }

    val state: StateFlow<DetailUiState> = combine(
        getIncidentDetail(incidentId),
        observeSession(),
        isWorking,
        waitedForRemote,
    ) { incident, user, working, waited ->
        when {
            incident != null -> DetailUiState.Ready(incident, user?.uid, working)
            waited -> DetailUiState.NotFound
            else -> DetailUiState.Loading
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    fun confirm() {
        val ready = state.value as? DetailUiState.Ready ?: return
        runWork {
            confirmIncident(ready.incident)
                .onSuccess { _events.send(DetailUiEvent.ShowMessage("¡Gracias! Tu confirmación ayuda a priorizar el reporte")) }
                .onFailure { _events.send(DetailUiEvent.ShowMessage(it.message ?: "No se pudo confirmar")) }
        }
    }

    fun advanceStatus() {
        val ready = state.value as? DetailUiState.Ready ?: return
        val next = ready.nextStatus ?: return
        runWork {
            updateIncidentStatus(ready.incident, next)
                .onSuccess { _events.send(DetailUiEvent.ShowMessage("Estado actualizado a ${next.label}")) }
                .onFailure { _events.send(DetailUiEvent.ShowMessage(it.message ?: "No se pudo actualizar")) }
        }
    }

    fun delete() {
        val ready = state.value as? DetailUiState.Ready ?: return
        runWork {
            deleteReport(ready.incident)
                .onSuccess { _events.send(DetailUiEvent.Deleted) }
                .onFailure { _events.send(DetailUiEvent.ShowMessage(it.message ?: "No se pudo eliminar")) }
        }
    }

    private fun runWork(block: suspend () -> Unit) {
        if (isWorking.value) return
        isWorking.value = true
        viewModelScope.launch {
            try {
                block()
            } finally {
                isWorking.value = false
            }
        }
    }
}
