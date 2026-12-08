package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AuthError
import com.nattwoo.alertavecinal.domain.model.ConfirmError
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository

/** Validación comunitaria: un voto por usuario, nunca sobre tu propio reporte. */
class ConfirmIncidentUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(incident: IncidentReport): Result<Unit> {
        val user = authRepository.currentUserOrNull()
            ?: return Result.failure(AuthError.NotAuthenticated)

        val error = when {
            incident.isAuthoredBy(user.uid) -> ConfirmError.OwnReport
            incident.isConfirmedBy(user.uid) -> ConfirmError.AlreadyConfirmed
            incident.status == IncidentStatus.RESOLVED -> ConfirmError.AlreadyResolved
            else -> null
        }
        if (error != null) return Result.failure(error)

        return runCatching {
            incidentRepository.confirmIncident(incident.id, user.uid, IncidentRules.REVIEW_THRESHOLD)
        }
    }
}
