package com.nattwoo.alertavecinal.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.userProfileChangeRequest
import com.nattwoo.alertavecinal.data.mapper.toDomain
import com.nattwoo.alertavecinal.domain.model.User
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

class AuthFailure(message: String) : Exception(message)

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.toDomain()) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override fun currentUserOrNull(): User? = auth.currentUser?.toDomain()

    override suspend fun signIn(email: String, password: String): User = mapErrors {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        requireNotNull(result.user).toDomain()
    }

    override suspend fun signUp(email: String, password: String): User = mapErrors {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = requireNotNull(result.user)
        user.updateProfile(userProfileChangeRequest { displayName = email.substringBefore("@") }).await()
        user.toDomain()
    }

    override suspend fun signOut() = auth.signOut()

    /** Traduce los errores de Firebase a mensajes claros en español. */
    private suspend fun <T> mapErrors(block: suspend () -> T): T = try {
        block()
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        throw AuthFailure("Correo o contraseña incorrectos")
    } catch (e: FirebaseAuthInvalidUserException) {
        throw AuthFailure("No existe una cuenta con ese correo")
    } catch (e: FirebaseAuthUserCollisionException) {
        throw AuthFailure("Ese correo ya tiene una cuenta")
    } catch (e: FirebaseNetworkException) {
        throw AuthFailure("Sin conexión. Revisa tu internet e intenta de nuevo")
    }
}
