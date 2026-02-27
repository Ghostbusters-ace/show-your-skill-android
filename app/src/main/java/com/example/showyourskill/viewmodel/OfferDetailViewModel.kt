package com.example.showyourskill.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showyourskill.data.repository.OfferRepository
import com.example.showyourskill.model.Offer
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OfferDetailUi(
    val loading: Boolean = true,
    val offer: Offer? = null,
    val isOwner: Boolean = false,
    val error: String? = null
)

class OfferDetailViewModel(
    private val repo: OfferRepository,
    private val userIdProvider: () -> String?
) : ViewModel() {

    private val _ui = MutableStateFlow(OfferDetailUi())
    val ui: StateFlow<OfferDetailUi> = _ui

    fun start(offerId: String) {
        // éviter de relancer si on a déjà des données
        if (_ui.value.offer?.id == offerId && !_ui.value.loading) return

        _ui.value = OfferDetailUi(loading = true)
        viewModelScope.launch {
            repo.observeOfferById(offerId)
                .onEach { offer ->
                    val isOwner = offer?.ownerId == userIdProvider()
                    _ui.value = OfferDetailUi(
                        loading = false,
                        offer = offer,
                        isOwner = isOwner,
                        error = if (offer == null) "Offre introuvable" else null
                    )
                }
                .catch { e ->
                    _ui.value = OfferDetailUi(loading = false, error = e.message)
                }
                .launchIn(this)
        }
    }
}