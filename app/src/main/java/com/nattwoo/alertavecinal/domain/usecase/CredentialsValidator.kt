package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AuthError
import com.nattwoo.alertavecinal.domain.model.IncidentRules

internal object CredentialsValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validate(email: String, password: String): AuthError? = when {
        !EMAIL_REGEX.matches(email) -> AuthError.InvalidEmail
        password.length < IncidentRules.PASSWORD_MIN -> AuthError.WeakPassword
        else -> null
    }
}
