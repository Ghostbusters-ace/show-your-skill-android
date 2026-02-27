package com.example.showyourskill.data.repository

import com.example.showyourskill.model.Message
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface ChatRepository {
    fun computeChatId(me: String, other: String): String
    suspend fun ensureChatExists(me: String, other: String): String
    fun observeMessages(chatId: String): Flow<List<Message>>
    suspend fun sendMessage(chatId: String, from: String, text: String)
}

class FirestoreChatRepository(
    private val db: FirebaseFirestore
) : ChatRepository {

    private fun chats() = db.collection("chats")

    override fun computeChatId(me: String, other: String): String {
        return if (me <= other) "${me}_${other}" else "${other}_${me}"
    }

    override suspend fun ensureChatExists(me: String, other: String): String {
        val chatId = computeChatId(me, other)
        val chatRef = chats().document(chatId)
        val snap = chatRef.get().await()
        if (!snap.exists()) {
            val data = mapOf(
                "members" to listOf(me, other),
                "lastMessage" to "",
                "updatedAt" to Timestamp.now()
            )
            chatRef.set(data).await()
        }
        return chatId
    }

    override fun observeMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val reg = chats().document(chatId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList()).isSuccess
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { d ->
                    d.toObject(Message::class.java)?.copy(id = d.id)
                } ?: emptyList()
                trySend(list).isSuccess
            }
        awaitClose { reg.remove() }
    }

    override suspend fun sendMessage(chatId: String, from: String, text: String) {
        val now = Timestamp.now()
        val msg = mapOf(
            "from" to from,
            "text" to text,
            "createdAt" to now
        )
        val chatRef = chats().document(chatId)
        chatRef.collection("messages").add(msg).await()
        chatRef.update(
            mapOf(
                "lastMessage" to text,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }
}