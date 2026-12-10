package com.nattwoo.alertavecinal.domain.model

enum class AppTheme { SYSTEM, LIGHT, DARK }

data class UserPreferences(
    val radiusKm: Int,
    val visibleCategories: Set<IncidentCategory>,
    val theme: AppTheme,
    /** false = los reportes resueltos no se muestran en el mapa ni en la lista. */
    val showResolved: Boolean,
) {
    companion object {
        val DEFAULT = UserPreferences(
            radiusKm = IncidentRules.DEFAULT_RADIUS_KM,
            visibleCategories = IncidentCategory.entries.toSet(),
            theme = AppTheme.SYSTEM,
            showResolved = false,
        )
    }
}
