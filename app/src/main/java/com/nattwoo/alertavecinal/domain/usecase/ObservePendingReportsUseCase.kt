package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow

class ObservePendingReportsUseCase(private val incidentRepository: IncidentRepository) {
    operator fun invoke(): Flow<Int> = incidentRepository.observePendingCount()
}
