package com.example.showyourskill.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showyourskill.data.repository.ChatRepository
import com.example.showyourskill.model.Message
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val input: String = "",
    val loading: Boolean = true,
    val error: String? = null
)

class ChatViewModel(
    private val repo: ChatRepository,
    private val chatId: String,
    private val myUid: String
) : ViewModel() {

    private val _ui = MutableStateFlow(ChatUiState())
    val ui: StateFlow<ChatUiState> = _ui

    init {
        viewModelScope.launch {
            repo.observeMessages(chatId).collect { msgs ->
                _ui.update { it.copy(messages = msgs, loading = false) }
            }
        }
    }

    fun updateInput(v: String) = _ui.update { it.copy(input = v) }

    fun send() {
        val text = _ui.value.input.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            try {
                _ui.update { it.copy(input = "", error = null) }
                repo.sendMessage(chatId, myUid, text)
            } catch (e: Exception) {
                _ui.update { it.copy(error = e.message ?: "Erreur d’envoi") }
            }
        }
    }
}