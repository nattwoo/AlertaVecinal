package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.location.LocationTracker
import com.nattwoo.alertavecinal.domain.model.GeoLocation

class GetCurrentLocationUseCase(private val locationTracker: LocationTracker) {
    suspend operator fun invoke(): GeoLocation? = locationTracker.getCurrentLocation()
}
