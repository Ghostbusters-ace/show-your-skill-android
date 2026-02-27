package com.example.showyourskill.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.example.showyourskill.data.repository.OfferRepository
import com.example.showyourskill.helpers.ensureLocationSettings
import com.example.showyourskill.helpers.getOneShotLocation
import com.example.showyourskill.ui.components.OSMPreview
import com.example.showyourskill.util.createTempImageUri
import com.example.showyourskill.util.notifySubmission
import com.example.showyourskill.util.reverseCityLabel
import com.example.showyourskill.viewmodel.AddOfferViewModel
import kotlinx.coroutines.launch

@Composable
fun AddOfferScreen(
    repo: OfferRepository,
    ownerIdProvider: () -> String?,
    onDone: () -> Unit,
    onCancel: () -> Unit
) {
    val vm: AddOfferViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddOfferViewModel(repo, ownerIdProvider) as T
        }
    })

    val ui by vm.ui.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()


    // ----- Gestion des photos -----

    val camPermission = Manifest.permission.CAMERA
    var camGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                camPermission
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val requestCamPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            camGranted = it
        }

    var pendingPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val takePicture =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) pendingPhotoUri?.let(vm::addPhotoUri)
            pendingPhotoUri = null
        }

    val pickPhoto =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) vm.addPhotoUri(uri)
        }

    LaunchedEffect(ui.done) {
        if (ui.done) {
            notifySubmission(
                context,
                title = "Soumission envoyée",
                body  = "Votre offre a été transmise. Vous recevrez une confirmation."
            )
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()) // Rendre la colonne scrollable
    ) {
        Text("Nouvelle offre", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = ui.title, onValueChange = vm::updateTitle,
            label = { Text("Titre") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = ui.description, onValueChange = vm::updateDescription,
            label = { Text("Description") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = ui.tagsInput, onValueChange = vm::updateTagsInput,
            label = { Text("Tags (séparés par des virgules)") }, modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        Text("Photos", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                val target = createTempImageUri(context)
                pendingPhotoUri = target
                if (camGranted) {
                    takePicture.launch(target)
                } else {
                    requestCamPermission.launch(camPermission)
                }
            }) { Text("Prendre une photo") }

            OutlinedButton(onClick = {
                pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) { Text("Depuis la galerie") }
        }

        if (ui.localPhotos.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text("${ui.localPhotos.size} photo(s) sélectionnée(s)")
            LazyRow(
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(112.dp) // Hauteur fixe pour la LazyRow
            ) {
                items(ui.localPhotos) { uri ->
                    SubcomposeAsyncImage(
                        model = uri,
                        contentDescription = null,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    ) { /* ... Gestion états image ... */ }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Localisation", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

// Launcher de permissions (FINE + COARSE)
        val locationPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { grants ->
            val fine = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarse = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (fine || coarse) {
                scope.launch {
                    // Vérifie les réglages (GPS/Wi‑Fi)
                    val ok = ensureLocationSettings(context)
                    if (!ok) {
                        // TODO: snackbar "Active la localisation (GPS/Wi‑Fi) dans les réglages"
                        return@launch
                    }
                    // One‑shot
                    val loc = getOneShotLocation(context)
                    if (loc != null) {
                        vm.updateLatLng(loc.latitude, loc.longitude)
                    } else {
                        // TODO: snackbar "Position indisponible"
                    }
                }
            } else {
                // TODO: snackbar "Permission localisation refusée"
            }
        }

        // Helper appelé par l’icône (et par un bouton si tu en veux un)
        fun onUseMyLocation() {
            val fineGranted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!fineGranted && !coarseGranted) {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
                return
            }

            scope.launch {

                val ok = ensureLocationSettings(context)
                if (!ok) {
                    // TODO: snackbar "Active la localisation (GPS/Wi‑Fi)"
                    return@launch
                }
                val loc = getOneShotLocation(context)
                if (loc != null) {
                    // 1) centre la carte
                    vm.updateLatLng(loc.latitude, loc.longitude)

                    // 2) récupère un libellé (ville) en background
                    val label = reverseCityLabel(context, loc.latitude, loc.longitude)

                    // 3) remplit le champ SANS effacer geoPoint
                    if (!label.isNullOrBlank()) {
                        vm.setLocationLabelFromGps(label)
                    } else {
                        vm.setLocationLabelFromGps("${"%.5f".format(loc.latitude)}, ${"%.5f".format(loc.longitude)}")
                    }
                } else {
                    // TODO: snackbar "Position indisponible"
                }

            }
        }


        OutlinedTextField(
            value = ui.locationInput,
            onValueChange = vm::updateLocationInput,
            label = { Text("Ville ou lieu (ex: Paris)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { vm.searchCity() } // ← lance le géocodage
            ),
            trailingIcon = {
                IconButton(onClick = { vm.searchCity() }) {
                    Icon(Icons.Filled.Search, contentDescription = "Rechercher")
                }
            }

        )

        OutlinedButton(onClick = { onUseMyLocation() }) {
            Icon(Icons.Filled.MyLocation, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Utiliser ma position")
        }

        // Prévisualisation de la carte
        if (ui.geoPoint != null) {
            Spacer(Modifier.height(8.dp))
            OSMPreview(
                lat = ui.geoPoint!!.latitude,     // ui.geoPoint est un org.osmdroid.util.GeoPoint ?
                lng = ui.geoPoint!!.longitude,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        if (ui.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(ui.error!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { vm.submit() }, // Appelle la nouvelle fonction submit()
                enabled = !ui.loading
            ) { Text("Publier") }

            OutlinedButton(onClick = onCancel) { Text("Annuler") }
        }

        if (ui.loading) {
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}