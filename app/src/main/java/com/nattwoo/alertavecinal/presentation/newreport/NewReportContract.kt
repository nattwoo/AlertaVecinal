package com.nattwoo.alertavecinal.presentation.newreport

import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.SubmissionResult

enum class LocationStatus { SEARCHING, FOUND, UNAVAILABLE }

data class NewReportUiState(
    val title: String = "",
    val description: String = "",
    val category: IncidentCategory? = null,
    val photoUri: String? = null,
    val location: GeoLocation? = null,
    val locationStatus: LocationStatus = LocationStatus.SEARCHING,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface NewReportUiEvent {
    data class Submitted(val result: SubmissionResult) : NewReportUiEvent
}
