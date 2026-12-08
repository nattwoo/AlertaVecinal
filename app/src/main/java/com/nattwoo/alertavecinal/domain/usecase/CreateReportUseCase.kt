package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AuthError
import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.domain.model.NewReportDraft
import com.nattwoo.alertavecinal.domain.model.ReportError
import com.nattwoo.alertavecinal.domain.model.SubmissionResult
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository

/** Valida el borrador y lo publica (o lo deja en cola si no hay conexión). */
class CreateReportUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(draft: NewReportDraft): Result<SubmissionResult> {
        val author = authRepository.currentUserOrNull()
            ?: return Result.failure(AuthError.NotAuthenticated)

        val clean = draft.copy(title = draft.title.trim(), description = draft.description.trim())
        validate(clean)?.let { return Result.failure(it) }

        return runCatching { incidentRepository.createReport(clean, author) }
    }

    private fun validate(draft: NewReportDraft): ReportError? = when {
        draft.title.length !in IncidentRules.TITLE_MIN..IncidentRules.TITLE_MAX -> ReportError.InvalidTitle
        draft.description.length !in IncidentRules.DESCRIPTION_MIN..IncidentRules.DESCRIPTION_MAX ->
            ReportError.InvalidDescription
        draft.category == null -> ReportError.MissingCategory
        draft.location == null -> ReportError.MissingLocation
        draft.photoReference.isNullOrBlank() -> ReportError.MissingPhoto
        else -> null
    }
}
