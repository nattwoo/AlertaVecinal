package com.nattwoo.alertavecinal.domain.model

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Coordenada geográfica independiente de cualquier SDK de mapas. */
data class GeoLocation(
    val latitude: Double,
    val longitude: Double,
) {
    /** Distancia en kilómetros usando la fórmula de Haversine. */
    fun distanceKmTo(other: GeoLocation): Double {
        val dLat = Math.toRadians(other.latitude - latitude)
        val dLon = Math.toRadians(other.longitude - longitude)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(other.latitude)) * sin(dLon / 2).pow(2)
        return 2 * EARTH_RADIUS_KM * asin(sqrt(a))
    }

    companion object {
        const val EARTH_RADIUS_KM = 6371.0
    }
}
