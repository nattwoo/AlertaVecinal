package com.nattwoo.alertavecinal.presentation.login

enum class LoginMode { SIGN_IN, SIGN_UP }

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val mode: LoginMode = LoginMode.SIGN_IN,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface LoginUiEvent {
    data object LoggedIn : LoginUiEvent
}
