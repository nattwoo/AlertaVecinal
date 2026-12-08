package com.nattwoo.alertavecinal.domain.model

enum class SubmissionResult {
    /** El reporte ya está en la nube. */
    SYNCED,

    /** No había conexión: se guardó en la cola local y se enviará después. */
    QUEUED,
}
