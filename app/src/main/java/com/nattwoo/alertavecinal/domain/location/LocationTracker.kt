package com.nattwoo.alertavecinal.domain.location

import com.nattwoo.alertavecinal.domain.model.GeoLocation

/** Contrato para obtener la ubicación. La implementación con GPS vive en la capa data. */
interface LocationTracker {
    /** Regresa null si no hay permiso o el GPS está apagado. */
    suspend fun getCurrentLocation(): GeoLocation?
}
