package com.example.showyourskill.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showyourskill.data.repository.OfferRepository
import com.example.showyourskill.util.geocodeCity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.util.GeoPoint

data class AddOfferUiState(
    val title: String = "",
    val description: String = "",
    val tagsInput: String = "",
    val locationInput: String = "", // Champ pour la ville/lieu
    val geoPoint: GeoPoint? = null, // Coordonnées après géocodage
    val localPhotos: List<Uri> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val done: Boolean = false
)

class AddOfferViewModel(
    private val repo: OfferRepository,
    private val ownerIdProvider: () -> String?
) : ViewModel() {

    private val _ui = MutableStateFlow(AddOfferUiState())
    val ui: StateFlow<AddOfferUiState> = _ui

    fun updateTitle(v: String) = _ui.update { it.copy(title = v, error = null) }
    fun updateDescription(v: String) = _ui.update { it.copy(description = v, error = null) }
    fun updateTagsInput(v: String) = _ui.update { it.copy(tagsInput = v, error = null) }
    fun setLocationLabelFromGps(label: String) {
        _ui.update { it.copy(locationInput = label) }
    }
    // 🔧 1) Quand l’utilisateur tape une ville, on efface un éventuel point déjà fixé
    fun updateLocationInput(v: String) =
        _ui.update { it.copy(locationInput = v, error = null, geoPoint = null) }

    fun addPhotoUri(uri: Uri) =
        _ui.update { it.copy(localPhotos = it.localPhotos + uri) }

    fun removePhotoUri(uri: Uri) =
        _ui.update { it.copy(localPhotos = it.localPhotos - uri) }


    // 🔧 2) Appelé par l’UI après "Utiliser ma position"
    fun updateLatLng(lat: Double, lng: Double) {
        _ui.update { it.copy(geoPoint = GeoPoint(lat, lng), error = null) }
    }


    // La fonction principale à appeler depuis l'UI
    fun submit() {
        viewModelScope.launch {
            val s = _ui.value
            if (s.title.isBlank() || s.description.isBlank()) {
                _ui.update { it.copy(error = "Titre et description sont requis") }
                return@launch
            }
            _ui.update { it.copy(loading = true, error = null) }


            // 3) Si l’UI a déjà un geoPoint (via "Utiliser ma position"), on ne régéocode pas.
            val point: GeoPoint? = s.geoPoint ?: run {
                if (s.locationInput.isBlank()) null
                else withContext(Dispatchers.IO) { geocodeCity(s.locationInput) }
            }


            if (s.locationInput.isNotBlank() && s.geoPoint == null && point == null) {
                _ui.update {
                    it.copy(loading = false, error = "Ville non trouvée. Veuillez vérifier le nom.")
                }
                return@launch
            }

            // Met à jour l’UI pour afficher la carte si on vient de géocoder
            if (s.geoPoint == null && point != null) {
                _ui.update { it.copy(geoPoint = point) }
            }

            submitWithLocation(point)
        }
    }

    fun searchCity() {
        val s = _ui.value
        if (s.locationInput.isBlank()) {
            _ui.update { it.copy(geoPoint = null, error = null) }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            val pt = withContext(Dispatchers.IO) { geocodeCity(s.locationInput) }
            if (pt == null) {
                _ui.update { it.copy(loading = false, error = "Ville non trouvée. Vérifie l’orthographe.") }
            } else {
                _ui.update { it.copy(loading = false, geoPoint = pt) } // OSMPreview s’affiche
            }
        }
    }

    private fun submitWithLocation(geo: GeoPoint?) {
        val s = _ui.value
        val uid = ownerIdProvider() ?: run {
            _ui.update { it.copy(error = "Utilisateur non connecté") }
            return
        }
        val tags = s.tagsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        viewModelScope.launch {
            try {

                // 🔧 4) Convertir le GeoPoint OSMDroid en GeoPoint Firestore AVANT d’appeler le repo
                val firestoreGeo: com.google.firebase.firestore.GeoPoint? =
                    geo?.let { com.google.firebase.firestore.GeoPoint(it.latitude, it.longitude) }

                val offerId = repo.createAndReturnId(
                    ownerId = uid,
                    title = s.title,
                    description = s.description,
                    tags = tags,
                    location = firestoreGeo      // <-- on passe un GeoPoint Firestore au repository
                )

                for (uri in s.localPhotos) {
                    try {
                        val url = repo.uploadOfferImageAndGetUrl(offerId, uri)
                        repo.attachPhotoUrl(offerId, url)
                    } catch (uploadException: Exception) {
                        android.util.Log.e("AddOfferViewModel", "Upload failed for $uri", uploadException)
                    }
                }

                _ui.update { it.copy(loading = false, done = true) }
            } catch (e: Exception) {
                _ui.update { it.copy(loading = false, error = e.message ?: "Erreur lors de la création de l'offre") }
            }
        }
    }
}