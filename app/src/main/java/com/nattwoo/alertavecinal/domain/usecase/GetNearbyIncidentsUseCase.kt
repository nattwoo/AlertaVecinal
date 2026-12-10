package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Reportes cercanos según el radio y las categorías guardadas en preferencias,
 * más un filtro opcional elegido en el mapa. Ordenados del más cercano al más lejano.
 * Los resueltos se ocultan (salvo que el usuario los active en Ajustes) para no saturar el mapa.
 */
class GetNearbyIncidentsUseCase(
    private val incidentRepository: IncidentRepository,
    private val preferencesRepository: PreferencesRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(
        center: GeoLocation,
        categoryFilter: IncidentCategory? = null,
    ): Flow<List<IncidentReport>> =
        preferencesRepository.preferences
            .distinctUntilChanged { old, new ->
                old.radiusKm == new.radiusKm &&
                    old.visibleCategories == new.visibleCategories &&
                    old.showResolved == new.showResolved
            }
            .flatMapLatest { prefs ->
                val radius = prefs.radiusKm.toDouble()
                incidentRepository.observeNearby(center, radius).map { reports ->
                    reports
                        .filter { it.category in prefs.visibleCategories }
                        .filter { prefs.showResolved || it.status != IncidentStatus.RESOLVED }
                        .filter { categoryFilter == null || it.category == categoryFilter }
                        .filter { center.distanceKmTo(it.location) <= radius }
                        .sortedBy { center.distanceKmTo(it.location) }
                }
            }
}
