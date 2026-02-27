package com.example.showyourskill.model

import com.google.firebase.Timestamp

data class Chat(
    val id: String = "",
    val members: List<String> = emptyList(),
    val lastMessage: String = "",
    val updatedAt: Timestamp = Timestamp.now()
)

data class Message(
    val id: String = "",
    val from: String = "",
    val text: String = "",
    val createdAt: Timestamp = Timestamp.now()
)