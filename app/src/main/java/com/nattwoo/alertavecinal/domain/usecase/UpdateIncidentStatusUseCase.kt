package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AuthError
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.StatusError
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository

/** Quien creó el reporte puede avanzarlo en su ciclo de vida (por ejemplo, marcarlo Resuelto). */
class UpdateIncidentStatusUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(incident: IncidentReport, newStatus: IncidentStatus): Result<Unit> {
        val user = authRepository.currentUserOrNull()
            ?: return Result.failure(AuthError.NotAuthenticated)
        if (!incident.isAuthoredBy(user.uid)) return Result.failure(StatusError.NotAuthor)
        if (newStatus.ordinal <= incident.status.ordinal) return Result.failure(StatusError.InvalidTransition)

        return runCatching { incidentRepository.updateStatus(incident.id, newStatus) }
    }
}
