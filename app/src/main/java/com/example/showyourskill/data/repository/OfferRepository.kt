package com.example.showyourskill.data.repository

import android.content.Context
import android.net.Uri
import com.example.showyourskill.model.Offer
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
//import org.osmdroid.util.GeoPoint // Utiliser le GeoPoint d'OSMDroid

import com.example.showyourskill.util.uploadImageAndGetUrl as uploadToCloudinary

interface OfferRepository {
    fun observeAll(): Flow<List<Offer>>

    // retourne l’ID du skill créé
    suspend fun createAndReturnId(
        ownerId: String,
        title: String,
        description: String,
        tags: List<String>,
        location: GeoPoint?
    ): String

    // Storage + Firestore
    suspend fun uploadOfferImageAndGetUrl(offerId: String, fileUri: Uri): String
    suspend fun attachPhotoUrl(offerId: String, url: String)


    suspend fun getOfferById(id: String): Offer?
    fun observeOfferById(id: String): kotlinx.coroutines.flow.Flow<Offer?>

}

class FirestoreOfferRepository(
    private val db: FirebaseFirestore,
    private val appContext: Context
) : OfferRepository {

    private fun offers() = db.collection("offers")

    override fun observeAll(): Flow<List<Offer>> = callbackFlow {
        val reg = offers()
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) { trySend(emptyList()).isSuccess; return@addSnapshotListener }
                val list = snap?.documents?.mapNotNull { d ->
                    d.toObject(Offer::class.java)?.copy(id = d.id)
                } ?: emptyList()
                trySend(list).isSuccess
            }
        awaitClose { reg.remove() }
    }

    override suspend fun createAndReturnId(
        ownerId: String,
        title: String,
        description: String,
        tags: List<String>,
        location: GeoPoint? // Reçoit un GeoPoint d'OSMDroid
    ): String {
        val firestoreLocation = location?.let {
            // Convertir en GeoPoint de Firestore avant l'écriture
            com.google.firebase.firestore.GeoPoint(it.latitude, it.longitude)
        }

        val data = mapOf(
            "ownerId" to ownerId,
            "title" to title,
            "description" to description,
            "tags" to tags,
            "photoUrls" to emptyList<String>(),
            "location" to firestoreLocation,
            "status" to "pending",
            "notifiedApproved" to false,
            "createdAt" to Timestamp.now()
        )
        return offers().add(data).await().id
    }

    override suspend fun uploadOfferImageAndGetUrl(offerId: String, fileUri: Uri): String {
        try {
            return uploadToCloudinary(appContext, fileUri, offerId)
        } catch (e: Exception) {
            throw Exception("Échec de l'envoi de l'image (id=$offerId): ${e.message}", e)
        }
    }

    override suspend fun attachPhotoUrl(offerId: String, url: String) {
        offers().document(offerId)
            .update("photoUrls", FieldValue.arrayUnion(url))
            .await()
    }


    override suspend fun getOfferById(id: String): Offer? {
        val snap = offers().document(id).get().await()
        return snap.toObject(Offer::class.java)?.copy(id = snap.id)
    }

    override fun observeOfferById(id: String) = callbackFlow {
        val reg = offers().document(id).addSnapshotListener { snap, _ ->
            trySend(snap?.toObject(Offer::class.java)?.copy(id = snap.id))
        }
        awaitClose { reg.remove() }
    }

}