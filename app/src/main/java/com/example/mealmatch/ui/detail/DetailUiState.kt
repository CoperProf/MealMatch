package com.example.mealmatch.ui.detail

import com.example.mealmatch.domain.model.MealMatch
import com.example.mealmatch.ui.components.UserMessage

/** Raisons pour lesquelles une recette n'a pas pu être affichée. */
enum class DetailError { NOT_FOUND, NO_CONNECTION, SERVICE }

/** États possibles de l'écran Détail ; un seul à la fois. */
sealed interface DetailUiState {

    /** Recette en cours de chargement. */
    data object Loading : DetailUiState

    /**
     * hasActiveList : false si aucun ingrédient n'est saisi ; l'écran invite alors à en ajouter
     * au lieu d'afficher un score.
     */
    data class Success(
        val match: MealMatch,
        val hasActiveList: Boolean,
        val isFavorite: Boolean,
        val isConfirmingRemoval: Boolean,
        val message: UserMessage?
    ) : DetailUiState

    /** Recette introuvable ou chargement impossible. */
    data class Error(val error: DetailError) : DetailUiState
}
