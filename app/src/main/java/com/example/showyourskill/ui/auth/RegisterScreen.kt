package com.example.showyourskill.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.showyourskill.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    vm: AuthViewModel,
    onGoLogin: () -> Unit,
    appName: String = "ShowYourSkill"
) {
    val form by vm.form.collectAsState()

    // Dégradé du titre basé sur le thème (primary -> secondary)
    val colors = MaterialTheme.colorScheme
    val titleBrush = remember {
        Brush.linearGradient(listOf(colors.primary, colors.secondary))
    }
    val titleText = remember(appName, titleBrush) {
        buildAnnotatedString {
            withStyle(SpanStyle(brush = titleBrush, fontWeight = FontWeight.Bold)) {
                append(appName)
            }
        }
    }

    // Contenu centré à l'écran
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Nom de l'app (gros + dégradé)
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            // Nom d'affichage
            OutlinedTextField(
                value = form.displayName,
                onValueChange = vm::updateDisplayName,
                label = { Text("Nom d'affichage") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Email
            OutlinedTextField(
                value = form.email,
                onValueChange = vm::updateEmail,
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Mot de passe (afficher/masquer)
            var showPassword by rememberSaveable { mutableStateOf(false) }
            OutlinedTextField(
                value = form.password,
                onValueChange = vm::updatePassword,
                label = { Text("Mot de passe (>= 6)") },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val txt = if (showPassword) "Masquer" else "Afficher"
                    TextButton(onClick = { showPassword = !showPassword }) { Text(txt) }
                },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                // onDone → tenter l’inscription
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onDone = { if (!form.loading) vm.signUp() }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (form.error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = form.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(20.dp))

            // Bouton "Créer le compte"
            Button(
                onClick = { vm.signUp() },
                enabled = !form.loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (form.loading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Créer le compte")
                }
            }

            // Lien pour revenir au login
            TextButton(
                onClick = onGoLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("J'ai déjà un compte")
            }
        }
    }
}