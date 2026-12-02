package com.example.mealmatch.ui.favorites

import com.example.mealmatch.domain.model.FavoriteMeal

/**
 * États exclusifs de Favoris (phase 8, 6). L'écran démarre en Loading, jamais en Empty (RE-02).
 * Une lecture impossible donne une liste vide, donc Empty (phase 7, 8.7).
 */
sealed interface FavoritesUiState {

    data object Loading : FavoritesUiState

    data class Success(
        val favorites: List<FavoriteMeal>,
        /** Favori dont le retrait attend une confirmation (D-081). */
        val pendingRemoval: FavoriteMeal?
    ) : FavoritesUiState

    data object Empty : FavoritesUiState
}
