package com.nattwoo.alertavecinal.domain.model

data class IncidentReport(
    val id: String,
    val title: String,
    val description: String,
    val category: IncidentCategory,
    val status: IncidentStatus,
    val location: GeoLocation,
    val photoUrl: String?,
    val authorId: String,
    val authorName: String,
    val createdAtMillis: Long,
    val confirmedBy: Set<String>,
    /** true mientras el reporte solo existe en el teléfono y espera a subirse. */
    val pendingSync: Boolean = false,
) {
    val confirmations: Int get() = confirmedBy.size

    fun isConfirmedBy(userId: String): Boolean = userId in confirmedBy

    fun isAuthoredBy(userId: String): Boolean = authorId == userId
}
