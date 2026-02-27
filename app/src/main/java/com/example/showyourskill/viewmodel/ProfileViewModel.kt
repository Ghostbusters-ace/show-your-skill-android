package com.example.showyourskill.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val successMsg: String? = null
)

class ProfileViewModel(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage
) : ViewModel() {

    private val _ui = MutableStateFlow(ProfileUiState())
    val ui: StateFlow<ProfileUiState> = _ui

    init {
        val user = auth.currentUser
        if (user != null) {
            _ui.value = ProfileUiState(
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty(),
                photoUrl = user.photoUrl?.toString()
            )
            // Optionnel : charger Firestore.users/{uid} pour surcharger si besoin
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { doc ->
                    val dn = doc.getString("displayName") ?: _ui.value.displayName
                    val pu = doc.getString("photoUrl") ?: _ui.value.photoUrl
                    _ui.value = _ui.value.copy(displayName = dn, photoUrl = pu)
                }
        } else {
            _ui.value = ProfileUiState(error = "Utilisateur non connecté")
        }
    }

    fun updateDisplayNameLocally(v: String) {
        _ui.value = _ui.value.copy(displayName = v, error = null, successMsg = null)
    }

    fun saveDisplayName() {
        val user = auth.currentUser ?: return
        val dn = _ui.value.displayName.trim()
        if (dn.isEmpty()) {
            _ui.value = _ui.value.copy(error = "Nom d'affichage vide")
            return
        }
        viewModelScope.launch {
            _ui.value = _ui.value.copy(loading = true, error = null, successMsg = null)
            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(dn).build())
                .addOnSuccessListener {
                    db.collection("users").document(user.uid)
                        .update(mapOf("displayName" to dn))
                        .addOnSuccessListener {
                            _ui.value = _ui.value.copy(loading = false, successMsg = "Nom mis à jour")
                        }
                        .addOnFailureListener { e ->
                            _ui.value = _ui.value.copy(loading = false, error = e.message)
                        }
                }
                .addOnFailureListener { e ->
                    _ui.value = _ui.value.copy(loading = false, error = e.message)
                }
        }
    }

    fun updatePhoto(uri: Uri) {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            _ui.value = _ui.value.copy(loading = true, error = null, successMsg = null)
            val ref = storage.reference.child("users/${user.uid}/avatar.jpg")
            ref.putFile(uri)
                .addOnSuccessListener {
                    ref.downloadUrl.addOnSuccessListener { dl ->
                        // maj FirebaseAuth
                        user.updateProfile(UserProfileChangeRequest.Builder().setPhotoUri(dl).build())
                            .addOnSuccessListener {
                                // maj Firestore
                                db.collection("users").document(user.uid)
                                    .update(mapOf("photoUrl" to dl.toString()))
                                    .addOnSuccessListener {
                                        _ui.value = _ui.value.copy(
                                            loading = false,
                                            photoUrl = dl.toString(),
                                            successMsg = "Photo mise à jour"
                                        )
                                    }
                                    .addOnFailureListener { e ->
                                        _ui.value = _ui.value.copy(loading = false, error = e.message)
                                    }
                            }
                            .addOnFailureListener { e ->
                                _ui.value = _ui.value.copy(loading = false, error = e.message)
                            }
                    }.addOnFailureListener { e ->
                        _ui.value = _ui.value.copy(loading = false, error = e.message)
                    }
                }
                .addOnFailureListener { e ->
                    _ui.value = _ui.value.copy(loading = false, error = e.message)
                }
        }
    }
}