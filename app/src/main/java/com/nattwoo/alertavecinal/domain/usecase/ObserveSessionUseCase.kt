package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.User
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveSessionUseCase(private val authRepository: AuthRepository) {
    operator fun invoke(): Flow<User?> = authRepository.currentUser
}
