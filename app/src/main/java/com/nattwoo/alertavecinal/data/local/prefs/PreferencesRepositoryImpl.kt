package com.nattwoo.alertavecinal.data.local.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.UserPreferences
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Ajustes personales guardados con Jetpack DataStore (funcionan sin conexión). */
@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            val defaults = UserPreferences.DEFAULT
            UserPreferences(
                radiusKm = prefs[KEY_RADIUS] ?: defaults.radiusKm,
                visibleCategories = prefs[KEY_CATEGORIES]
                    ?.mapNotNull { name -> IncidentCategory.entries.firstOrNull { it.name == name } }
                    ?.toSet()
                    ?.takeIf { it.isNotEmpty() }
                    ?: defaults.visibleCategories,
                theme = prefs[KEY_THEME]
                    ?.let { name -> AppTheme.entries.firstOrNull { it.name == name } }
                    ?: defaults.theme,
                showResolved = prefs[KEY_SHOW_RESOLVED] ?: defaults.showResolved,
            )
        }

    override suspend fun setRadiusKm(radiusKm: Int) {
        dataStore.edit { it[KEY_RADIUS] = radiusKm }
    }

    override suspend fun setVisibleCategories(categories: Set<IncidentCategory>) {
        dataStore.edit { it[KEY_CATEGORIES] = categories.map { category -> category.name }.toSet() }
    }

    override suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { it[KEY_THEME] = theme.name }
    }

    override suspend fun setShowResolved(show: Boolean) {
        dataStore.edit { it[KEY_SHOW_RESOLVED] = show }
    }

    private companion object {
        val KEY_RADIUS = intPreferencesKey("radius_km")
        val KEY_CATEGORIES = stringSetPreferencesKey("visible_categories")
        val KEY_THEME = stringPreferencesKey("theme")
        val KEY_SHOW_RESOLVED = booleanPreferencesKey("show_resolved")
    }
}
