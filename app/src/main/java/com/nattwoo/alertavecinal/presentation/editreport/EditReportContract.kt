package com.nattwoo.alertavecinal.presentation.editreport

import com.nattwoo.alertavecinal.domain.model.IncidentCategory

sealed interface EditReportUiState {
    data object Loading : EditReportUiState

    data object NotFound : EditReportUiState

    data class Editing(
        val title: String,
        val description: String,
        val category: IncidentCategory?,
        val photoUrl: String?,
        val isSaving: Boolean = false,
        val errorMessage: String? = null,
    ) : EditReportUiState
}

sealed interface EditReportUiEvent {
    data object Saved : EditReportUiEvent
}
