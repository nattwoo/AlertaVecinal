package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AuthError
import com.nattwoo.alertavecinal.domain.model.EditError
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.ReportError
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository

/**
 * El autor puede corregir el título, la descripción y la categoría mientras el reporte está Pendiente.
 * Después ya no: otros vecinos lo confirmaron tal como estaba.
 */
class UpdateReportUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        incident: IncidentReport,
        title: String,
        description: String,
        category: IncidentCategory?,
    ): Result<Unit> {
        val user = authRepository.currentUserOrNull()
            ?: return Result.failure(AuthError.NotAuthenticated)
        if (!incident.isAuthoredBy(user.uid)) return Result.failure(EditError.NotAuthor)
        if (incident.status != IncidentStatus.PENDING) return Result.failure(EditError.NotEditable)

        val cleanTitle = title.trim()
        val cleanDescription = description.trim()
        ReportValidator.validateTexts(cleanTitle, cleanDescription)?.let { return Result.failure(it) }
        if (category == null) return Result.failure(ReportError.MissingCategory)

        return runCatching {
            incidentRepository.updateReport(incident.id, cleanTitle, cleanDescription, category)
        }
    }
}
