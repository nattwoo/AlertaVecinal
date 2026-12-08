package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository

class UpdateThemeUseCase(private val repository: PreferencesRepository) {
    suspend operator fun invoke(theme: AppTheme) = repository.setTheme(theme)
}
