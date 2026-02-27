package com.example.showyourskill.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.compose.AsyncImagePainter
import com.example.showyourskill.ui.components.OfferLocationCard
import com.example.showyourskill.viewmodel.OfferDetailViewModel

@Composable
fun OfferDetailScreen(
    vm: OfferDetailViewModel,
    offerId: String,
    onContactOwner: (ownerId: String) -> Unit,
    onEditOffer: (offerId: String) -> Unit
) {
    LaunchedEffect(offerId) { vm.start(offerId) }
    val ui by vm.ui.collectAsState()

    if (ui.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    if (ui.error != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(ui.error ?: "Erreur")
        }
        return
    }
    val offer = ui.offer ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Image principale (16:9) à changer
        val imageUrl = remember(offer.photoUrls) { offer.photoUrls.firstOrNull() }
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = null
            ) {
                when (painter.state) {
                    is AsyncImagePainter.State.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(strokeWidth = 2.dp)
                        }
                    }

                    is AsyncImagePainter.State.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Aperçu indisponible")
                        }
                    }

                    else -> SubcomposeAsyncImageContent()
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = offer.title,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = offer.description,
            style = MaterialTheme.typography.bodyMedium
        )

        if (offer.tags.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                offer.tags.forEach { tag ->
                    AssistChip(onClick = {}, label = { Text(tag) })
                }
            }
        }

        if (offer.location != null) {
            Spacer(Modifier.height(16.dp))
            OfferLocationCard(
                title = offer.title,
                lat = offer.location.latitude,
                lng = offer.location.longitude,
                animateMap = true
            )
        }

        Spacer(Modifier.weight(1f))

        // Barre d’actions
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Contacter le créateur
            val contactEnabled = !ui.isOwner
            Button(
                onClick = { onContactOwner(offer.ownerId) },
                enabled = contactEnabled,
                modifier =
                    Modifier
                        .weight(1f)
                        .semantics {
                            if (!contactEnabled) {
                                disabled()
                                contentDescription = "Contacter (désactivé : c’est votre annonce)"
                            }
                        },
                            colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) { Text("Contacter") }

            // Modifier si propriétaire
            if (ui.isOwner) {
                OutlinedButton(
                    onClick = { onEditOffer(offer.id) },
                    modifier = Modifier.weight(1f)
                ) { Text("Modifier") }
            }
        }
    }
}