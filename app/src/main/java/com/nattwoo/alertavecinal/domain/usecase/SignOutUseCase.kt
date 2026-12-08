package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.repository.AuthRepository

class SignOutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() = authRepository.signOut()
}
