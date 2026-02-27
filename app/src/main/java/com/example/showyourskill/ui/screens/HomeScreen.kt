package com.example.showyourskill.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.compose.AsyncImagePainter
import com.example.showyourskill.data.repository.OfferRepository
import com.example.showyourskill.model.Offer
import com.example.showyourskill.viewmodel.OfferListViewModel

@Composable
fun HomeScreen(
    repo: OfferRepository,
    onOpenOffer: (String) -> Unit,
    onOpenAdd: () -> Unit
) {
    val vm: OfferListViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OfferListViewModel(repo) as T
            }
        }
    )

    val query by vm.query.collectAsState()
    val items by vm.filtered.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Recherche
        OutlinedTextField(
            value = query,
            onValueChange = vm::updateQuery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            singleLine = true,
            label = { Text("Rechercher une compétence, un mot-clé…") }
        )

        Spacer(Modifier.height(4.dp))

        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucune offre pour le moment.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { offer ->
                    OfferCard(offer = offer, onClick = { onOpenOffer(offer.id) })
                }
            }
        }
    }
}

@Composable
private fun OfferCard(offer: Offer, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                val imageUrl = remember(offer.photoUrls) { offer.photoUrls.firstOrNull() }
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                ) {
                    when (painter.state) {
                        is AsyncImagePainter.State.Loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(strokeWidth = 2.dp)
                            }
                        }
                        is AsyncImagePainter.State.Error -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Aperçu indisponible", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        else -> SubcomposeAsyncImageContent()
                    }
                }
            }
            Column(Modifier.padding(10.dp)) {
                Text(offer.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(offer.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (offer.tags.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(offer.tags.joinToString(" • "), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}