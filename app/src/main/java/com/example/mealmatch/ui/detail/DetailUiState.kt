package com.example.mealmatch.ui.detail

import com.example.mealmatch.domain.model.MealMatch
import com.example.mealmatch.ui.components.UserMessage

enum class DetailError { NOT_FOUND, NO_CONNECTION, SERVICE }

/** États exclusifs du Détail (phase 8, 5). Pas d'état vide : les replis sont dans Success. */
sealed interface DetailUiState {

    data object Loading : DetailUiState

    /**
     * hasActiveList : false si aucun ingrédient n'est saisi ; l'écran invite alors à en ajouter
     * au lieu d'afficher un score (D-087).
     */
    data class Success(
        val match: MealMatch,
        val hasActiveList: Boolean,
        val isFavorite: Boolean,
        val isConfirmingRemoval: Boolean,
        val message: UserMessage?
    ) : DetailUiState

    data class Error(val error: DetailError) : DetailUiState
}
