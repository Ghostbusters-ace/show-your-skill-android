package com.example.showyourskill.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint

data class Offer(
    val id: String = "",             // id du document Firestore (on le remplit côté repo)
    val ownerId: String = "",        // uid FirebaseAuth du propriétaire de l’offre
    val title: String = "",
    val description: String = "",
    val tags: List<String> = emptyList(),
    val photoUrls: List<String> = emptyList(), // pour plus tard (Storage)
    val location: GeoPoint? = null,
    val status: String = "pending",
    val notifiedApproved: Boolean = false,
    val createdAt: Timestamp = Timestamp.now()
)