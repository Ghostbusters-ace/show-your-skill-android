package com.example.showyourskill.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

sealed interface AuthResult {
    data object Success : AuthResult
    data class Error(val message: String) : AuthResult
}

interface AuthRepository {
    val authState: Flow<FirebaseUser?>
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signUp(displayName: String, email: String, password: String): AuthResult
    suspend fun signOut()
}

class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val users: UserRepository
) : AuthRepository {

    override val authState: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { a -> trySend(a.currentUser).isSuccess }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser) // emit current
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signIn(email: String, password: String): AuthResult = try {
        auth.signInWithEmailAndPassword(email, password).await()
        AuthResult.Success
    } catch (e: Exception) {
        AuthResult.Error(e.message ?: "Erreur de connexion")
    }

    override suspend fun signUp(displayName: String, email: String, password: String): AuthResult = try {
        auth.createUserWithEmailAndPassword(email, password).await()
        val user = auth.currentUser ?: return AuthResult.Error("Utilisateur introuvable après inscription")

        // Mettre à jour le displayName Firebase
        val req = userProfileChangeRequest { this.displayName = displayName }
        user.updateProfile(req).await()

        // Créer le profil Firestore si absent
        users.createProfileIfMissing(user, displayName)

        AuthResult.Success
    } catch (e: Exception) {
        AuthResult.Error(e.message ?: "Erreur d'inscription")
    }

    override suspend fun signOut() {
        auth.signOut()
    }
}
