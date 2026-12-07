package com.example.mealmatch.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmatch.R
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.repository.FavoritesRepository
import com.example.mealmatch.ui.components.UserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel de Favoris : observe la base et gère le retrait avec confirmation. */
class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val pendingRemoval = MutableStateFlow<FavoriteMeal?>(null)

    // Séparé des états de la liste : le retrait du dernier favori s'affiche aussi sur l'écran vide.
    private val _message = MutableStateFlow<UserMessage?>(null)
    val message: StateFlow<UserMessage?> = _message.asStateFlow()

    val uiState: StateFlow<FavoritesUiState> = combine(
        favoritesRepository.observeFavorites(),
        pendingRemoval
    ) { favorites, pendingRemoval ->
        if (favorites.isEmpty()) {
            FavoritesUiState.Empty
        } else {
            FavoritesUiState.Success(favorites, pendingRemoval)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FavoritesUiState.Loading
    )

    /** Cœur touché : ouvre la confirmation pour ce favori. */
    fun onRemoveClick(favorite: FavoriteMeal) {
        pendingRemoval.value = favorite
    }

    /** Ferme la confirmation sans rien retirer. */
    fun onDismissRemoval() {
        pendingRemoval.value = null
    }

    /** Retrait confirmé : supprime le favori et affiche un message. */
    fun onConfirmRemoval() {
        val favorite = pendingRemoval.value ?: return
        pendingRemoval.value = null
        viewModelScope.launch {
            val removed = favoritesRepository.remove(favorite.meal.id)
            _message.value = UserMessage(if (removed) R.string.favorite_removed else R.string.favorite_remove_failed)
        }
    }

    /** Appelé par l'écran une fois le message affiché. */
    fun onMessageShown() {
        _message.value = null
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
