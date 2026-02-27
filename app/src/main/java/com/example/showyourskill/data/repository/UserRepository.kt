package com.example.showyourskill.data.repository

import com.example.showyourskill.model.AppUser
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface UserRepository {
    suspend fun createProfileIfMissing(user: FirebaseUser, displayName: String? = null)
    suspend fun getUser(uid: String): AppUser?
}


class FirestoreUserRepository(
    private val db: FirebaseFirestore
) : UserRepository {

    private fun users() = db.collection("users")

    override suspend fun createProfileIfMissing(user: FirebaseUser, displayName: String?) {
        val doc = users().document(user.uid).get().await()
        if (!doc.exists()) {
            val profile = AppUser(
                uid = user.uid,
                displayName = displayName ?: (user.displayName ?: ""),
                email = user.email ?: ""
            )
            users().document(user.uid).set(profile).await()
        }
    }

    override suspend fun getUser(uid: String): AppUser? {
        val snap = users().document(uid).get().await()
        return snap.toObject(AppUser::class.java)
    }
}
