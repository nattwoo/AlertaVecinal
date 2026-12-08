package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.first

/** Muestra u oculta una categoría. Siempre queda al menos una visible. */
class ToggleCategoryVisibilityUseCase(private val repository: PreferencesRepository) {
    suspend operator fun invoke(category: IncidentCategory) {
        val current = repository.preferences.first().visibleCategories
        val updated = if (category in current) current - category else current + category
        if (updated.isNotEmpty()) repository.setVisibleCategories(updated)
    }
}
