package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.domain.model.ReportError

/** Reglas del texto de un reporte, compartidas por crear y editar. */
internal object ReportValidator {
    fun validateTexts(title: String, description: String): ReportError? = when {
        title.length !in IncidentRules.TITLE_MIN..IncidentRules.TITLE_MAX -> ReportError.InvalidTitle
        description.length !in IncidentRules.DESCRIPTION_MIN..IncidentRules.DESCRIPTION_MAX -> ReportError.InvalidDescription
        else -> null
    }
}
