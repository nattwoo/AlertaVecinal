package com.nattwoo.alertavecinal.presentation.settings

import com.nattwoo.alertavecinal.domain.model.UserPreferences

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences.DEFAULT,
    val pendingReports: Int = 0,
    val userEmail: String = "",
    val isSyncing: Boolean = false,
)

sealed interface SettingsUiEvent {
    data object SignedOut : SettingsUiEvent
    data class ShowMessage(val text: String) : SettingsUiEvent
}
