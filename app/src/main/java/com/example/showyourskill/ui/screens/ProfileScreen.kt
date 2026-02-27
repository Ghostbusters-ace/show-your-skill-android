package com.example.showyourskill.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.showyourskill.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    vm: ProfileViewModel
) {
    val ui by vm.ui.collectAsState()

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? -> if (uri != null) vm.updatePhoto(uri) }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Profil", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        // Avatar
        AsyncImage(
            model = ui.photoUrl ?: "https://placehold.co/200x200?text=Avatar",
            contentDescription = "Photo de profil",
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
        )
        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            enabled = !ui.loading,
            onClick = { pickImage.launch("image/*") }
        ) { Text("Changer la photo") }

        Spacer(Modifier.height(24.dp))

        // Email (lecture seule)
        OutlinedTextField(
            value = ui.email,
            onValueChange = {},
            label = { Text("Email") },
            readOnly = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        // Display name (éditable)
        OutlinedTextField(
            value = ui.displayName,
            onValueChange = vm::updateDisplayNameLocally,
            label = { Text("Nom d'affichage") },
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { vm.saveDisplayName() },
            enabled = !ui.loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (ui.loading) CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary
            ) else Text("Enregistrer")
        }

        if (ui.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(ui.error ?: "", color = MaterialTheme.colorScheme.error)
        }
        if (ui.successMsg != null) {
            Spacer(Modifier.height(8.dp))
            Text(ui.successMsg ?: "", color = MaterialTheme.colorScheme.primary)
        }
    }
}