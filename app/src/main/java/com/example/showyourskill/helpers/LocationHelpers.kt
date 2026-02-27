
package com.example.showyourskill.helpers

import android.Manifest
import android.content.Context
import android.location.Location
import com.google.android.gms.location.*
import com.google.android.gms.common.api.ResolvableApiException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume

/**
 * Vérifie les réglages de localisation (GPS/Wi‑Fi). Retourne true si c’est OK.
 * Ici, on N’OUVRE PAS le dialog système (RESOLUTION_REQUIRED) – on renvoie false
 * et on affiche un message à l’écran.
 */
@androidx.annotation.RequiresPermission(anyOf = [
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
])
suspend fun ensureLocationSettings(context: Context): Boolean {
    val client = LocationServices.getSettingsClient(context)
    val req = LocationSettingsRequest.Builder()
        .addLocationRequest(
            LocationRequest.Builder(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY, /*interval*/ 10_000L
            ).setMinUpdateIntervalMillis(5_000L).build()
        ).build()

    return try {
        client.checkLocationSettings(req).await()
        true
    } catch (e: Exception) {
        // Si besoin tu peux détecter ResolvableApiException et lancer un flow de résolution
        // via ActivityResultContracts.StartIntentSenderForResult. MVP : on retourne false.
        false
    }
}

/**
 * Récupère UNE position :
 * 1) tente lastLocation,
 * 2) sinon getCurrentLocation avec timeout (5s).
 */
@androidx.annotation.RequiresPermission(anyOf = [
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
])
suspend fun getOneShotLocation(context: Context): Location? {
    val fused = LocationServices.getFusedLocationProviderClient(context)

    // 1) Rapide
    val last = fused.lastLocation.awaitOrNull()
    if (last != null) return last

    // 2) One‑shot + timeout
    return withTimeout(5_000L) {
        suspendCancellableCoroutine { cont ->
            val cts = com.google.android.gms.tasks.CancellationTokenSource()
            fused.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cts.token
            ).addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
            cont.invokeOnCancellation { cts.cancel() }
        }
    }
}

/** Extensions Tasks → coroutines */
suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.cancel(it) }
    }

suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitOrNull(): T? =
    try { await() } catch (_: Throwable) { null }
