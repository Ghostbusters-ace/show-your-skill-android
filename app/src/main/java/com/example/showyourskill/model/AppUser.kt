package com.example.showyourskill.model

import com.google.firebase.Timestamp

data class AppUser(

    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val bio: String = "",
    val skillsOffered: List<String> = emptyList(),
    val skillsWanted: List<String> = emptyList(),
    val rating: Double = 0.0,
    val ratingsCount: Int = 0,
    val locationVisible: Boolean = true,
    val lastActive: Timestamp = Timestamp.now() ,
    val createdAt: Timestamp = Timestamp.now()

)
