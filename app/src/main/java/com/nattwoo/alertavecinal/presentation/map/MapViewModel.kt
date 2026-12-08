package com.nattwoo.alertavecinal.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.network.NetworkMonitor
import com.nattwoo.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import com.nattwoo.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObservePreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MapViewModel @Inject constructor(
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val getNearbyIncidents: GetNearbyIncidentsUseCase,
    observePreferences: ObservePreferencesUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private data class Center(val location: GeoLocation, val isFallback: Boolean)

    private val center = MutableStateFlow<Center?>(null)
    private val category = MutableStateFlow<IncidentCategory?>(null)
    private val query = MutableStateFlow("")

    private val _events = Channel<MapUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val state: StateFlow<MapUiState> = center.filterNotNull()
        .flatMapLatest { c ->
            combine(
                category.flatMapLatest { getNearbyIncidents(c.location, it) },
                observePreferences(),
                networkMonitor.isOnline,
                category,
                query,
            ) { incidents, prefs, online, selected, text ->
                MapUiState.Ready(
                    center = c.location,
                    usingFallbackLocation = c.isFallback,
                    incidents = if (text.isBlank()) incidents else incidents.filter { it.title.contains(text.trim(), ignoreCase = true) },
                    radiusKm = prefs.radiusKm,
                    selectedCategory = selected,
                    visibleCategories = prefs.visibleCategories,
                    isOnline = online,
                    query = text,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapUiState.Loading)

    /** Lo llama la pantalla con el resultado del diálogo de permisos. */
    fun onLocationPermissionResult(granted: Boolean) {
        viewModelScope.launch {
            val location = if (granted) getCurrentLocation() else null
            if (location == null) {
                _events.send(
                    MapUiEvent.ShowMessage(
                        if (granted) "Enciende la ubicación para ver tu zona" else "Sin permiso de ubicación: mostrando el centro de la ciudad",
                    ),
                )
            }
            center.value = Center(location ?: FALLBACK_CENTER, isFallback = location == null)
        }
    }

    fun onCategorySelected(selected: IncidentCategory?) {
        category.value = selected
    }

    fun onQueryChange(text: String) {
        query.value = text
    }

    private companion object {
        /** Centro de Oaxaca de Juárez, por si no hay GPS. */
        val FALLBACK_CENTER = GeoLocation(17.0606, -96.7253)
    }
}
