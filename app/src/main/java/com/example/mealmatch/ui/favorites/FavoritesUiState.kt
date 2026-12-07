package com.example.mealmatch.ui.favorites

import com.example.mealmatch.domain.model.FavoriteMeal

/**
 * États possibles de l'écran Favoris. L'écran démarre en Loading pour ne pas afficher « aucun favori »
 * avant la première lecture. Une lecture impossible donne une liste vide, donc Empty.
 */
sealed interface FavoritesUiState {

    /** Première lecture de la base en cours. */
    data object Loading : FavoritesUiState

    /** Au moins un favori, du plus récent au plus ancien. */
    data class Success(
        val favorites: List<FavoriteMeal>,
        /** Favori dont le retrait attend une confirmation ; null si aucune fenêtre n'est ouverte. */
        val pendingRemoval: FavoriteMeal?
    ) : FavoritesUiState

    /** Aucun favori enregistré. */
    data object Empty : FavoritesUiState
}
