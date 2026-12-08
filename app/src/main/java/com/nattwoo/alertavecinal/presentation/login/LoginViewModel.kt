package com.nattwoo.alertavecinal.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nattwoo.alertavecinal.domain.usecase.SignInUseCase
import com.nattwoo.alertavecinal.domain.usecase.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signIn: SignInUseCase,
    private val signUp: SignUpUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<LoginUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, errorMessage = null) }

    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, errorMessage = null) }

    fun onModeChange(mode: LoginMode) = _state.update { it.copy(mode = mode, errorMessage = null) }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = when (current.mode) {
                LoginMode.SIGN_IN -> signIn(current.email, current.password)
                LoginMode.SIGN_UP -> signUp(current.email, current.password)
            }
            result
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(LoginUiEvent.LoggedIn)
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.message ?: "Algo salió mal") }
                }
        }
    }
}
