// ui/AppRoot.kt
package com.example.showyourskill.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.showyourskill.data.repository.ChatRepository
import com.example.showyourskill.data.repository.OfferRepository
import com.example.showyourskill.ui.widgets.AppTopBar
import com.example.showyourskill.navigation.AppNavHost
import com.example.showyourskill.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(
    authVm: AuthViewModel,
    offerRepo: OfferRepository,
    chatRepo: ChatRepository,
    appName: String = "ShowYourSkill"
) {
    val currentUser by authVm.currentUser.collectAsState()
    val isLoggedIn = currentUser != null
    val nav = rememberNavController()

    // Observe route courante pour décider TopBar/FAB
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()

    // TopBar seulement si connecté ET pas sur auth/*
    val showTopBar = isLoggedIn && !currentRoute.startsWith("auth/")

    Scaffold(
        topBar = {
            if (showTopBar) {
                AppTopBar(
                    title = appName,
                    isLoggedIn = true,
                    onLogout = { authVm.signOut() },
                    onBack = {
                        if (nav.previousBackStackEntry != null) nav.popBackStack()
                    }.takeIf { nav.previousBackStackEntry != null },
                    onOpenMessages = { nav.navigate("messages") },
                    onOpenSettings = { nav.navigate("settings") },
                    onOpenProfile = { nav.navigate("profile") }
                )
            }
        },
        floatingActionButton = {
            if (isLoggedIn && currentRoute == "home") {
                FloatingActionButton(onClick = { nav.navigate("offer/add") }) {
                    Icon(Icons.Filled.Add, contentDescription = "Publier une offre")
                }
            }
        }
    ) { innerPadding ->
        // Le NavHost est paddé par le Scaffold parent
        AppNavHost(
            nav = nav,
            authVm = authVm,
            offerRepo = offerRepo,
            chatRepo = chatRepo,
            contentPadding = innerPadding
        )
    }

    // Redirection auto selon l’état d’auth
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            nav.navigate("home") { popUpTo(0) { inclusive = true } }
        } else {
            nav.navigate("auth/login") { popUpTo(0) { inclusive = true } }
        }
    }
}