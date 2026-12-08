package com.nattwoo.alertavecinal.presentation.map

import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport

sealed interface MapUiState {
    /** Esperando el permiso o la primera lectura del GPS. */
    data object Loading : MapUiState

    data class Ready(
        val center: GeoLocation,
        /** true si no hubo GPS y se usa una ubicación por defecto. */
        val usingFallbackLocation: Boolean,
        val incidents: List<IncidentReport>,
        val radiusKm: Int,
        val selectedCategory: IncidentCategory?,
        val visibleCategories: Set<IncidentCategory>,
        val isOnline: Boolean,
        val query: String,
    ) : MapUiState {
        val nearest: IncidentReport? get() = incidents.firstOrNull()
    }
}

sealed interface MapUiEvent {
    data class ShowMessage(val text: String) : MapUiEvent
}
