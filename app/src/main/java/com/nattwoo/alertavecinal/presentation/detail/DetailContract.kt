package com.nattwoo.alertavecinal.presentation.detail

import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus

sealed interface DetailUiState {
    data object Loading : DetailUiState

    data object NotFound : DetailUiState

    data class Ready(
        val incident: IncidentReport,
        val currentUserId: String?,
        val isWorking: Boolean,
    ) : DetailUiState {
        val isAuthor: Boolean get() = currentUserId != null && incident.isAuthoredBy(currentUserId)
        val alreadyConfirmed: Boolean get() = currentUserId != null && incident.isConfirmedBy(currentUserId)
        val canConfirm: Boolean
            get() = !isAuthor && !alreadyConfirmed && !incident.pendingSync && incident.status != IncidentStatus.RESOLVED

        /** Siguiente estado que puede asignar el autor, o null si ya está resuelto. */
        val nextStatus: IncidentStatus?
            get() = IncidentStatus.entries.getOrNull(incident.status.ordinal + 1)
                ?.takeIf { isAuthor && !incident.pendingSync }
    }
}

sealed interface DetailUiEvent {
    data class ShowMessage(val text: String) : DetailUiEvent
}
