package com.example.showyourskill.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showyourskill.data.repository.OfferRepository
import com.example.showyourskill.model.Offer
import kotlinx.coroutines.flow.*

class OfferListViewModel(
    repo: OfferRepository
) : ViewModel() {

    // Flux temps réel de toutes les offres (depuis Firestore)
    private val allOffers: Flow<List<Offer>> = repo.observeAll()

    // Recherche
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    fun updateQuery(v: String) { _query.value = v }

    // Liste filtrée (titre/description/tags)
    val filtered: StateFlow<List<Offer>> =
        combine(allOffers, _query) { offers, q ->
            val s = q.trim()
            if (s.isEmpty()) offers
            else {
                val needle = s.lowercase()
                offers.filter { o ->
                    o.title.lowercase().contains(needle) ||
                            o.description.lowercase().contains(needle) ||
                            o.tags.any { it.lowercase().contains(needle) }
                }
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )
}