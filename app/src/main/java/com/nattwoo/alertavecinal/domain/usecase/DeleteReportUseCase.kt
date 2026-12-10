package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AuthError
import com.nattwoo.alertavecinal.domain.model.EditError
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository

/** Solo el autor puede eliminar su reporte, en cualquier estado. */
class DeleteReportUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(incident: IncidentReport): Result<Unit> {
        val user = authRepository.currentUserOrNull()
            ?: return Result.failure(AuthError.NotAuthenticated)
        if (!incident.isAuthoredBy(user.uid)) return Result.failure(EditError.NotAuthor)

        return runCatching { incidentRepository.deleteReport(incident) }
    }
}
