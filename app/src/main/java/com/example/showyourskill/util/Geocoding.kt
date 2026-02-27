package com.example.showyourskill.util

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.json.JSONArray
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

private val client = OkHttpClient.Builder()
    .callTimeout(15, TimeUnit.SECONDS)
    .build()

// User-Agent centralisé pour Nominatim, conformément à leur politique
private const val NOMINATIM_USER_AGENT = "ShowYourSkill/1.0 (contact: dev@showyourskill.app)"

/**
 * Géocode une ville via Nominatim (OSM) et renvoie un GeoPoint (lat/lon).
 * Respecte la politique: User-Agent explicite, 1 req/s, et prévoir du cache côté app.
 * https://operations.osmfoundation.org/policies/nominatim/
 */
fun geocodeCity(cityName: String): GeoPoint? {
    if (cityName.isBlank()) return null

    // Construit proprement l'URL: https://nominatim.openstreetmap.org/search?q=...&format=json&limit=1
    val base = "https://nominatim.openstreetmap.org/search".toHttpUrl()
    val url = base.newBuilder()
        .addQueryParameter("q", cityName)
        .addQueryParameter("format", "json")
        .addQueryParameter("limit", "1")
        // (optionnel) limite par pays, ex: France → .addQueryParameter("countrycodes", "fr")
        .build()

    val request = Request.Builder()
        .url(url)
        // Nominatim: User-Agent requis (évite le UA par défaut des libs HTTP)
        .header("User-Agent", NOMINATIM_USER_AGENT)
        .build()

    return try {
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")

            val body = response.body?.string().orEmpty()
            val arr = JSONArray(body)
            if (arr.length() == 0) return null

            val first = arr.getJSONObject(0)
            // Nominatim renvoie lat/lon en "String" → toDouble()
            val lat = first.getString("lat").toDouble()
            val lon = first.getString("lon").toDouble()
            GeoPoint(lat, lon)
        }
    } catch (e: Exception) {
        // log si besoin
        null
    }
}


/**
 * Retourne un libellé court de ville à partir d'un (lat, lon).
 * Essaie d'abord Android Geocoder (local), qui peut parfois renvoyer vide
 * selon la présence du backend ou la richesse des données de l'appareil. ¹
 *
 * ¹ https://developer.android.com/reference/android/location/Geocoder
 */
suspend fun reverseGeocodeCity(
    context: Context,
    lat: Double,
    lon: Double,
    locale: Locale = Locale.FRANCE
): String? = withContext(Dispatchers.IO) {
    if (!Geocoder.isPresent()) return@withContext null  // backend absent → passe au fallback ¹

    return@withContext runCatching {
        val geocoder = Geocoder(context, locale)
        val list = geocoder.getFromLocation(lat, lon, 1)  // peut renvoyer une liste vide ¹
        val a = list?.firstOrNull()
        // On privilégie: ville > subAdmin (département) > admin (région) > pays
        a?.locality
            ?: a?.subAdminArea
            ?: a?.adminArea
            ?: a?.countryName
    }.getOrNull()
}

/**
 * Reverse via Nominatim (OSM) pour obtenir un libellé de ville.
 * Politique : User-Agent requis et éviter toute surcharge (≤ 1 req/s). ²
 *
 * ² https://operations.osmfoundation.org/policies/nominatim/
 */
suspend fun reverseGeocodeCityNominatim(
    lat: Double,
    lon: Double
): String? = withContext(Dispatchers.IO) {
    val url = "https://nominatim.openstreetmap.org/reverse" +
            "?lat=$lat&lon=$lon&format=json&zoom=10&addressdetails=1"

    val req = Request.Builder()
        .url(url)
        .header("User-Agent", NOMINATIM_USER_AGENT)
        .build()

    return@withContext runCatching {
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val body = resp.body?.string().orEmpty()
            if (body.isBlank()) return@use null

            val json = JSONObject(body)
            val addr = json.optJSONObject("address") ?: return@use null

            // Essaye plusieurs niveaux typiques retournés par Nominatim
            addr.optString("city").takeIf { it.isNotBlank() }
                ?: addr.optString("town").takeIf { it.isNotBlank() }
                ?: addr.optString("village").takeIf { it.isNotBlank() }
                ?: addr.optString("municipality").takeIf { it.isNotBlank() }
                ?: addr.optString("county").takeIf { it.isNotBlank() }
                ?: addr.optString("state").takeIf { it.isNotBlank() }
                ?: addr.optString("country").takeIf { it.isNotBlank() }
        }
    }.getOrNull()
}

/**
 * Essaie Geocoder puis Nominatim; retourne un libellé "ville" ou null.
 */
suspend fun reverseCityLabel(
    context: Context,
    lat: Double,
    lon: Double
): String? {
    // 1) Geocoder local
    reverseGeocodeCity(context, lat, lon)?.let { return it }
    // 2) Fallback Nominatim
    return reverseGeocodeCityNominatim(lat, lon)
}
