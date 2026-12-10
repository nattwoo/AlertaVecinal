package com.nattwoo.alertavecinal.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.usecase.ObservePendingReportsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObservePreferencesUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObserveSessionUseCase
import com.nattwoo.alertavecinal.domain.usecase.SignOutUseCase
import com.nattwoo.alertavecinal.domain.usecase.SyncPendingReportsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ToggleCategoryVisibilityUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateSearchRadiusUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateShowResolvedUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateThemeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observePreferences: ObservePreferencesUseCase,
    observePendingReports: ObservePendingReportsUseCase,
    observeSession: ObserveSessionUseCase,
    private val updateSearchRadius: UpdateSearchRadiusUseCase,
    private val toggleCategoryVisibility: ToggleCategoryVisibilityUseCase,
    private val updateTheme: UpdateThemeUseCase,
    private val updateShowResolved: UpdateShowResolvedUseCase,
    private val syncPendingReports: SyncPendingReportsUseCase,
    private val signOut: SignOutUseCase,
) : ViewModel() {

    private val isSyncing = MutableStateFlow(false)

    private val _events = Channel<SettingsUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val state: StateFlow<SettingsUiState> = combine(
        observePreferences(),
        observePendingReports(),
        observeSession(),
        isSyncing,
    ) { prefs, pending, user, syncing ->
        SettingsUiState(
            preferences = prefs,
            pendingReports = pending,
            userEmail = user?.email.orEmpty(),
            isSyncing = syncing,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onRadiusChange(km: Int) {
        viewModelScope.launch { updateSearchRadius(km) }
    }

    fun onToggleCategory(category: IncidentCategory) {
        viewModelScope.launch { toggleCategoryVisibility(category) }
    }

    fun onThemeChange(theme: AppTheme) {
        viewModelScope.launch { updateTheme(theme) }
    }

    fun onShowResolvedChange(show: Boolean) {
        viewModelScope.launch { updateShowResolved(show) }
    }

    fun onSyncNow() {
        if (isSyncing.value) return
        isSyncing.value = true
        viewModelScope.launch {
            val sent = runCatching { syncPendingReports() }.getOrDefault(0)
            isSyncing.value = false
            _events.send(
                SettingsUiEvent.ShowMessage(
                    if (sent > 0) "Se enviaron $sent reportes" else "No se pudo enviar: revisa tu conexión",
                ),
            )
        }
    }

    fun onSignOut() {
        viewModelScope.launch {
            signOut()
            _events.send(SettingsUiEvent.SignedOut)
        }
    }
}
