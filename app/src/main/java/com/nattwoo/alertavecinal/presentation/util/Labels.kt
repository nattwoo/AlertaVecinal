package com.nattwoo.alertavecinal.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.presentation.theme.Retro
import java.util.Locale
import java.util.concurrent.TimeUnit

/** Textos visibles para los enums del dominio (el dominio no sabe de idiomas ni de UI). */
val IncidentCategory.label: String
    get() = when (this) {
        IncidentCategory.POTHOLE -> "Bache"
        IncidentCategory.LIGHTING -> "Alumbrado"
        IncidentCategory.GARBAGE -> "Basura"
        IncidentCategory.WATER_LEAK -> "Fuga de agua"
        IncidentCategory.SECURITY -> "Seguridad"
    }

/** Nombre corto para los filtros del mapa. */
val IncidentCategory.shortLabel: String
    get() = when (this) {
        IncidentCategory.POTHOLE -> "Baches"
        IncidentCategory.WATER_LEAK -> "Agua"
        else -> label
    }

/** Letra que se dibuja dentro del marcador del mapa. */
val IncidentCategory.symbol: String
    get() = when (this) {
        IncidentCategory.POTHOLE -> "B"
        IncidentCategory.LIGHTING -> "L"
        IncidentCategory.GARBAGE -> "R"
        IncidentCategory.WATER_LEAK -> "A"
        IncidentCategory.SECURITY -> "S"
    }

val IncidentStatus.label: String
    get() = when (this) {
        IncidentStatus.PENDING -> "Pendiente"
        IncidentStatus.IN_REVIEW -> "En revisión"
        IncidentStatus.RESOLVED -> "Resuelto"
    }

/** Color de la etiqueta de estado. */
val IncidentStatus.badgeColor: Color
    @Composable get() = when (this) {
        IncidentStatus.PENDING -> Retro.colors.peach
        IncidentStatus.IN_REVIEW -> Retro.colors.lilac
        IncidentStatus.RESOLVED -> Retro.colors.surface
    }

fun timeAgo(millis: Long, now: Long = System.currentTimeMillis()): String {
    val diff = (now - millis).coerceAtLeast(0)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        minutes < 1 -> "justo ahora"
        minutes < 60 -> "hace $minutes min"
        hours < 24 -> "hace $hours h"
        days == 1L -> "ayer"
        else -> "hace $days días"
    }
}

fun formatDistance(km: Double): String =
    if (km < 1) "a ${(km * 1000).toInt()} m" else String.format(Locale.US, "a %.1f km", km)

fun formatCoordinates(latitude: Double, longitude: Double): String =
    String.format(Locale.US, "%.4f, %.4f", latitude, longitude)
