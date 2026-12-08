package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.User
import com.nattwoo.alertavecinal.domain.repository.AuthRepository

class SignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        val cleanEmail = email.trim()
        CredentialsValidator.validate(cleanEmail, password)?.let { return Result.failure(it) }
        return runCatching { authRepository.signIn(cleanEmail, password) }
    }
}
