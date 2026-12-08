package com.nattwoo.alertavecinal.domain.model

/** Reglas de negocio compartidas por los casos de uso. */
object IncidentRules {
    /** Confirmaciones necesarias para que un reporte pase de Pendiente a En revisión. */
    const val REVIEW_THRESHOLD = 5

    const val MIN_RADIUS_KM = 1
    const val MAX_RADIUS_KM = 10
    const val DEFAULT_RADIUS_KM = 2

    const val TITLE_MIN = 5
    const val TITLE_MAX = 80
    const val DESCRIPTION_MIN = 10
    const val DESCRIPTION_MAX = 500
    const val PASSWORD_MIN = 6
}
