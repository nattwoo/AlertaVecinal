package com.nattwoo.alertavecinal.domain.repository

import com.nattwoo.alertavecinal.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>

    fun currentUserOrNull(): User?

    suspend fun signIn(email: String, password: String): User

    suspend fun signUp(email: String, password: String): User

    suspend fun signOut()
}
