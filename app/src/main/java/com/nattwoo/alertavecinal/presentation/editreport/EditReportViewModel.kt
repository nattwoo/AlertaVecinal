package com.nattwoo.alertavecinal.presentation.editreport

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.usecase.GetIncidentDetailUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateReportUseCase
import com.nattwoo.alertavecinal.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class EditReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getIncidentDetail: GetIncidentDetailUseCase,
    private val updateReport: UpdateReportUseCase,
) : ViewModel() {

    private val incidentId: String = checkNotNull(savedStateHandle[Routes.ARG_INCIDENT_ID])
    private var original: IncidentReport? = null

    private val _state = MutableStateFlow<EditReportUiState>(EditReportUiState.Loading)
    val state: StateFlow<EditReportUiState> = _state.asStateFlow()

    private val _events = Channel<EditReportUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        // Se carga una sola vez para llenar el formulario con los datos actuales.
        viewModelScope.launch {
            val incident = withTimeoutOrNull(5_000) { getIncidentDetail(incidentId).filterNotNull().first() }
            original = incident
            _state.value = incident?.let {
                EditReportUiState.Editing(
                    title = it.title,
                    description = it.description,
                    category = it.category,
                    photoUrl = it.photoUrl,
                )
            } ?: EditReportUiState.NotFound
        }
    }

    fun onTitleChange(value: String) = updateForm { it.copy(title = value, errorMessage = null) }

    fun onDescriptionChange(value: String) = updateForm { it.copy(description = value, errorMessage = null) }

    fun onCategorySelected(category: IncidentCategory) = updateForm { it.copy(category = category, errorMessage = null) }

    fun save() {
        val form = _state.value as? EditReportUiState.Editing ?: return
        val incident = original ?: return
        if (form.isSaving) return
        updateForm { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            updateReport(incident, form.title, form.description, form.category)
                .onSuccess {
                    updateForm { it.copy(isSaving = false) }
                    _events.send(EditReportUiEvent.Saved)
                }
                .onFailure { error ->
                    updateForm { it.copy(isSaving = false, errorMessage = error.message ?: "No se pudo guardar") }
                }
        }
    }

    private fun updateForm(change: (EditReportUiState.Editing) -> EditReportUiState.Editing) {
        _state.update { current -> if (current is EditReportUiState.Editing) change(current) else current }
    }
}
