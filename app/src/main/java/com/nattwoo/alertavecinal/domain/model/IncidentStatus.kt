package com.nattwoo.alertavecinal.domain.model

/** Ciclo de vida de una incidencia. El orden importa: solo se avanza, nunca se regresa. */
enum class IncidentStatus {
    PENDING,
    IN_REVIEW,
    RESOLVED,
}
