package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository

/** Muestra u oculta los reportes resueltos en el mapa y la lista. */
class UpdateShowResolvedUseCase(private val repository: PreferencesRepository) {
    suspend operator fun invoke(show: Boolean) = repository.setShowResolved(show)
}
