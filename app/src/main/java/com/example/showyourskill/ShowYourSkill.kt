package com.example.showyourskill

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.showyourskill.data.repository.FirebaseAuthRepository
import com.example.showyourskill.data.repository.FirestoreChatRepository
import com.example.showyourskill.data.repository.FirestoreOfferRepository
import com.example.showyourskill.data.repository.FirestoreUserRepository
import com.example.showyourskill.navigation.AppNavHost
import com.example.showyourskill.ui.AppRoot
import com.example.showyourskill.ui.theme.ShowYourSkillTheme
import com.example.showyourskill.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowYourSkillApp() {
    var darkTheme by remember { mutableStateOf(false) }

    ShowYourSkillTheme(darkTheme = darkTheme) {

        // Firebase
        val auth = remember { FirebaseAuth.getInstance() }
        val db = remember { FirebaseFirestore.getInstance() }
        val appContext = LocalContext.current.applicationContext

        // Repos
        val userRepo = remember { FirestoreUserRepository(db) }
        val authRepo = remember { FirebaseAuthRepository(auth, userRepo) }
        val offerRepo = remember { FirestoreOfferRepository(db, appContext) }
        val chatRepo = remember { FirestoreChatRepository(db) }

        // VM Auth
        val authVm: AuthViewModel = viewModel(
            factory = viewModelFactory { initializer { AuthViewModel(authRepo) } }
        )

        // Scaffold global
        AppRoot(
            authVm = authVm,
            offerRepo = offerRepo,
            chatRepo = chatRepo,
            appName = "ShowYourSkill"
        )
    }
}