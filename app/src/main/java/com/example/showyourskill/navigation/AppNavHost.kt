package com.example.showyourskill.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.showyourskill.data.repository.ChatRepository
import com.example.showyourskill.data.repository.OfferRepository
import com.example.showyourskill.ui.auth.LoginScreen
import com.example.showyourskill.ui.auth.RegisterScreen
import com.example.showyourskill.ui.screens.AddOfferScreen
import com.example.showyourskill.ui.screens.ChatScreen
import com.example.showyourskill.ui.screens.HomeScreen
import com.example.showyourskill.ui.screens.OfferDetailScreen
import com.example.showyourskill.ui.screens.ProfileScreen
import com.example.showyourskill.viewmodel.AuthViewModel
import com.example.showyourskill.viewmodel.OfferDetailViewModel
import com.example.showyourskill.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

@Composable
fun AppNavHost(
    nav: NavHostController,
    authVm: AuthViewModel,
    offerRepo: OfferRepository,
    chatRepo: ChatRepository,
    contentPadding: PaddingValues
) {
    val currentUser = authVm.currentUser.collectAsState().value
    val start = if (currentUser == null) "auth/login" else "home"

    NavHost(
        navController = nav,
        startDestination = start,
        modifier = Modifier.padding(contentPadding) // <- le padding du Scaffold parent
    ) {
        // Auth
        composable("auth/login") {
            LoginScreen(
                vm = authVm,
                onGoRegister = { nav.navigate("auth/register") }
            )
        }
        composable("auth/register") {
            RegisterScreen(
                vm = authVm,
                onGoLogin = { nav.popBackStack() }
            )
        }

        // Home (sans Scaffold)
        composable("home") {
            HomeScreen(
                repo = offerRepo,
                onOpenAdd = { nav.navigate("offer/add") },
                onOpenOffer = { id -> nav.navigate("offer/$id") }
            )
        }

        // Add offer
        composable("offer/add") {
            AddOfferScreen(
                repo = offerRepo,
                ownerIdProvider = { authVm.currentUser.value?.uid },
                onDone = {
                    nav.navigate("home") { popUpTo("home") { inclusive = true } }
                },
                onCancel = { nav.popBackStack() }
            )
        }

        composable("profile") {
            val vm: ProfileViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        ProfileViewModel(
                            auth = FirebaseAuth.getInstance(),
                            db = FirebaseFirestore.getInstance(),
                            storage = FirebaseStorage.getInstance()
                        )
                    }
                }
            )
            ProfileScreen(vm = vm)
        }

        composable("offer/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: return@composable

            val vm: OfferDetailViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        OfferDetailViewModel(
                            repo = offerRepo,
                            userIdProvider = { FirebaseAuth.getInstance().currentUser?.uid }
                        )
                    }
                }
            )

            OfferDetailScreen(
                vm = vm,
                offerId = id,
                onContactOwner = { ownerUid ->
                    val me = FirebaseAuth.getInstance().currentUser?.uid
                    if (ownerUid.isNotBlank() && ownerUid != me) {
                        nav.navigate("chat/$ownerUid")
                    }
                },
                onEditOffer = { offerId ->
                    nav.navigate("offer/edit/$offerId")
                }
            )
        }

        composable("chat/{otherUid}") { backStackEntry ->
            val myUid = FirebaseAuth.getInstance().currentUser?.uid
                ?: return@composable

            val otherUid = backStackEntry.arguments?.getString("otherUid")
                ?: return@composable

            ChatScreen(
                chatRepo = chatRepo,
                myUid = myUid,
                otherUid = otherUid,
                ensureChat = { me, other -> chatRepo.ensureChatExists(me, other) },
                onBack = { nav.popBackStack() }
            )
        }

    }
}