package com.example.showyourskill.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.showyourskill.data.repository.ChatRepository
import com.example.showyourskill.viewmodel.ChatUiState
import com.example.showyourskill.viewmodel.ChatViewModel

@Composable
fun ChatScreen(
    chatRepo: ChatRepository,
    myUid: String,
    otherUid: String,
    ensureChat: suspend (String, String) -> String, // FirestoreChatRepository::ensureChatExists
    onBack: () -> Unit
) {
    // On crée/obtient le chatId une fois
    var chatId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(myUid, otherUid) {
        chatId = ensureChat(myUid, otherUid)
    }

    if (chatId == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Ouverture du chat…")
        }
        return
    }

    val vm: ChatViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChatViewModel(chatRepo, chatId!!, myUid) as T
        }
    })

    val ui: ChatUiState by vm.ui.collectAsState()

    Column(Modifier.fillMaxSize()) {
        // (Optionnel) petite top-bar simplifiée
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("Retour") }
            Text("Discussion", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(48.dp))
        }

        // Liste des messages
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(ui.messages, key = { it.id }) { msg ->
                val mine = msg.from == myUid
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        Modifier
                            .widthIn(min = 40.dp, max = 280.dp)
                            .background(
                                if (mine) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(10.dp)
                    ) {
                        Text(
                            msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = if (mine) TextAlign.End else TextAlign.Start
                        )
                    }
                }
            }
        }

        // Input bar
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = ui.input,
                onValueChange = vm::updateInput,
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Écrire un message…") }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = vm::send, enabled = ui.input.isNotBlank()) {
                Text("Envoyer")
            }
        }
    }
}
