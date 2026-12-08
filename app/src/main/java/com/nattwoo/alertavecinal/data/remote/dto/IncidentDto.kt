package com.nattwoo.alertavecinal.data.remote.dto

/**
 * Documento de la colección "incidents" en Firestore.
 * Usa var y valores por defecto porque Firestore lo crea por reflexión.
 */
data class IncidentDto(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var category: String = "",
    var status: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    /** Geohash de la ubicación: permite consultas por cercanía. */
    var geohash: String = "",
    var photoUrl: String? = null,
    var authorId: String = "",
    var authorName: String = "",
    var createdAt: Long = 0L,
    /** UIDs de quienes confirmaron. Garantiza un voto por usuario. */
    var confirmedBy: List<String> = emptyList(),
)
