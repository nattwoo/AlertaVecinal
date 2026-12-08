package com.nattwoo.alertavecinal.presentation.newreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.NewReportDraft
import com.nattwoo.alertavecinal.domain.usecase.CreateReportUseCase
import com.nattwoo.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewReportViewModel @Inject constructor(
    private val createReport: CreateReportUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(NewReportUiState())
    val state: StateFlow<NewReportUiState> = _state.asStateFlow()

    private val _events = Channel<NewReportUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onTitleChange(value: String) = _state.update { it.copy(title = value, errorMessage = null) }

    fun onDescriptionChange(value: String) = _state.update { it.copy(description = value, errorMessage = null) }

    fun onCategorySelected(category: IncidentCategory) = _state.update { it.copy(category = category, errorMessage = null) }

    fun onPhotoSelected(uri: String) = _state.update { it.copy(photoUri = uri, errorMessage = null) }

    /** Las coordenadas se toman automáticamente del GPS. */
    fun onLocationPermissionResult(granted: Boolean) {
        if (!granted) {
            _state.update { it.copy(locationStatus = LocationStatus.UNAVAILABLE) }
            return
        }
        _state.update { it.copy(locationStatus = LocationStatus.SEARCHING) }
        viewModelScope.launch {
            val location = getCurrentLocation()
            _state.update {
                it.copy(
                    location = location,
                    locationStatus = if (location != null) LocationStatus.FOUND else LocationStatus.UNAVAILABLE,
                )
            }
        }
    }

    fun submit() {
        val current = _state.value
        if (current.isSubmitting) return
        _state.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val draft = NewReportDraft(
                title = current.title,
                description = current.description,
                category = current.category,
                location = current.location,
                photoReference = current.photoUri,
            )
            createReport(draft)
                .onSuccess { result ->
                    _state.update { it.copy(isSubmitting = false) }
                    _events.send(NewReportUiEvent.Submitted(result))
                }
                .onFailure { error ->
                    _state.update { it.copy(isSubmitting = false, errorMessage = error.message ?: "No se pudo publicar") }
                }
        }
    }
}
