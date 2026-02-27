// ui/widgets/AppTopBar.kt
package com.example.showyourskill.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    isLoggedIn: Boolean,
    onLogout: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onOpenMessages: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onOpenProfile: (() -> Unit)? = null,
    gradientTitle: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val titleText = if (gradientTitle) {
        val brush = remember { Brush.linearGradient(listOf(colors.primary, colors.secondary)) }
        buildAnnotatedString { withStyle(SpanStyle(brush = brush, fontWeight = FontWeight.Bold)) { append(title) } }
    } else buildAnnotatedString { append(title) }

    var menuOpen by remember { mutableStateOf(false) }

    CenterAlignedTopAppBar(
        title = { Text(titleText, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Retour")
                }
            }
        },
        actions = {
            if (isLoggedIn) {
                if (onOpenMessages != null) {
                    IconButton(onClick = onOpenMessages) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Messages")
                    }
                }
                if (onOpenProfile != null) {
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "Profil")
                    }
                }

                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        if (onOpenSettings != null) {
                            DropdownMenuItem(
                                text = { Text("Paramètres") },
                                onClick = { menuOpen = false; onOpenSettings() }
                            )
                        }
                        if (onLogout != null) {
                            DropdownMenuItem(
                                text = { Text("Déconnexion") },
                                onClick = { menuOpen = false; onLogout() }
                            )
                        }
                    }
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            navigationIconContentColor = colors.onSurface,
            actionIconContentColor = colors.onSurface
        )
    )
}