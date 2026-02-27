package com.example.showyourskill.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun OfferLocationCard(
    title: String,
    lat: Double,
    lng: Double,
    animateMap: Boolean = true
) {
    val ctx = LocalContext.current

    Card(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Localisation", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            OSMPreview(
                lat = lat,
                lng = lng,
                animate = animateMap,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(Modifier.height(12.dp))

            // Bouton Itinéraire (ouvre Google Maps ou toute app compatible "geo:")
            Button(
                onClick = {
                    val label = try {
                        URLEncoder.encode(title, StandardCharsets.UTF_8.name())
                    } catch (_: Exception) {
                        title
                    }
                    val uri = "geo:$lat,$lng?q=$lat,$lng($label)".toUri()
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        // Optionnel : forcer Google Maps si dispo
                        setPackage("com.google.android.apps.maps")
                    }
                    try {
                        ctx.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        // Fallback : ouvrir avec n'importe quelle app de cartes
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Itinéraire")
            }
        }
    }
}