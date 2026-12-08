package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.UserPreferences
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObservePreferencesUseCase(private val repository: PreferencesRepository) {
    operator fun invoke(): Flow<UserPreferences> = repository.preferences
}
