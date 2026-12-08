package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.repository.IncidentRepository

class SyncPendingReportsUseCase(private val incidentRepository: IncidentRepository) {
    suspend operator fun invoke(): Int = incidentRepository.syncPendingReports()
}
