package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow

class GetIncidentDetailUseCase(private val incidentRepository: IncidentRepository) {
    operator fun invoke(incidentId: String): Flow<IncidentReport?> =
        incidentRepository.observeIncident(incidentId)
}
