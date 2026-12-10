package com.nattwoo.alertavecinal.domain.repository

import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setRadiusKm(radiusKm: Int)

    suspend fun setVisibleCategories(categories: Set<IncidentCategory>)

    suspend fun setTheme(theme: AppTheme)

    suspend fun setShowResolved(show: Boolean)
}
