package com.nattwoo.alertavecinal.data.mapper

import com.nattwoo.alertavecinal.data.local.entity.IncidentEntity
import com.nattwoo.alertavecinal.data.remote.dto.IncidentDto
import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.NewReportDraft
import com.nattwoo.alertavecinal.domain.model.User

/*
 * Mappers entre las tres representaciones de un reporte:
 * IncidentDto (Firestore) <-> IncidentEntity (Room) -> IncidentReport (dominio).
 * Ni los DTOs ni las entidades salen de la capa data.
 */

private const val SEPARATOR = ","

private fun String.toCategory(): IncidentCategory =
    IncidentCategory.entries.firstOrNull { it.name == this } ?: IncidentCategory.POTHOLE

private fun String.toStatus(): IncidentStatus =
    IncidentStatus.entries.firstOrNull { it.name == this } ?: IncidentStatus.PENDING

fun IncidentDto.toEntity(): IncidentEntity = IncidentEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    status = status,
    latitude = latitude,
    longitude = longitude,
    photoUrl = photoUrl,
    localPhotoPath = null,
    authorId = authorId,
    authorName = authorName,
    createdAt = createdAt,
    confirmedBy = confirmedBy.joinToString(SEPARATOR),
    pendingSync = false,
)

fun IncidentEntity.toDomain(): IncidentReport = IncidentReport(
    id = id,
    title = title,
    description = description,
    category = category.toCategory(),
    status = status.toStatus(),
    location = GeoLocation(latitude, longitude),
    // Mientras no se sube, se muestra la foto guardada en el teléfono.
    photoUrl = photoUrl ?: localPhotoPath?.let { "file://$it" },
    authorId = authorId,
    authorName = authorName,
    createdAtMillis = createdAt,
    confirmedBy = confirmedBy.split(SEPARATOR).filter { it.isNotBlank() }.toSet(),
    pendingSync = pendingSync,
)

fun IncidentEntity.toDto(uploadedPhotoUrl: String): IncidentDto = IncidentDto(
    id = id,
    title = title,
    description = description,
    category = category,
    status = status,
    latitude = latitude,
    longitude = longitude,
    photoUrl = uploadedPhotoUrl,
    authorId = authorId,
    authorName = authorName,
    createdAt = createdAt,
    confirmedBy = emptyList(),
)

/** Convierte un borrador ya validado en un reporte local en cola. */
fun NewReportDraft.toPendingEntity(
    id: String,
    author: User,
    localPhotoPath: String,
    nowMillis: Long,
): IncidentEntity {
    val location = requireNotNull(location) { "El borrador debe estar validado" }
    val category = requireNotNull(category) { "El borrador debe estar validado" }
    return IncidentEntity(
        id = id,
        title = title,
        description = description,
        category = category.name,
        status = IncidentStatus.PENDING.name,
        latitude = location.latitude,
        longitude = location.longitude,
        photoUrl = null,
        localPhotoPath = localPhotoPath,
        authorId = author.uid,
        authorName = author.displayName,
        createdAt = nowMillis,
        confirmedBy = "",
        pendingSync = true,
    )
}
