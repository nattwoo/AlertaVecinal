package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository

class UpdateSearchRadiusUseCase(private val repository: PreferencesRepository) {
    suspend operator fun invoke(radiusKm: Int) {
        repository.setRadiusKm(radiusKm.coerceIn(IncidentRules.MIN_RADIUS_KM, IncidentRules.MAX_RADIUS_KM))
    }
}
