package com.nattwoo.alertavecinal.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.usecase.ObservePreferencesUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Ready(val isLoggedIn: Boolean, val theme: AppTheme) : MainUiState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    observeSession: ObserveSessionUseCase,
    observePreferences: ObservePreferencesUseCase,
) : ViewModel() {
    val state: StateFlow<MainUiState> = combine(observeSession(), observePreferences()) { user, prefs ->
        MainUiState.Ready(isLoggedIn = user != null, theme = prefs.theme)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MainUiState.Loading)
}
