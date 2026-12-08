package com.nattwoo.alertavecinal.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Copia local de un reporte. Sirve como caché para el modo sin conexión
 * y como cola de sincronización (pendingSync = true).
 */
@Entity(
    tableName = "incidents",
    indices = [Index("latitude"), Index("longitude"), Index("pendingSync")],
)
data class IncidentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String?,
    /** Ruta de la foto comprimida guardada en el teléfono (para la cola y el modo sin conexión). */
    val localPhotoPath: String?,
    val authorId: String,
    val authorName: String,
    val createdAt: Long,
    /** UIDs separados por coma. */
    val confirmedBy: String,
    val pendingSync: Boolean,
)
