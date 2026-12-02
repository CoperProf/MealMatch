package com.example.mealmatch.ui.results

import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.MealMatch
import com.example.mealmatch.domain.model.ResultsFilter
import com.example.mealmatch.ui.components.UserMessage

enum class EmptyReason {
    /** Liste perdue après la mort du processus (R-33). */
    NO_INGREDIENTS,
    NO_MATCH,
    NO_MATCH_WITH_FILTERS,

    /** Sans connexion, et aucun favori ne correspond (B-09). */
    NO_MATCH_OFFLINE
}

/** Les quatre états exclusifs de Résultats (phase 8, 4). */
sealed interface ResultsUiState {

    /** isLong : plus de 10 secondes d'attente, l'écran propose Cancel (RE-09). */
    data class Loading(val ingredientCount: Int, val isLong: Boolean = false) : ResultsUiState

    data class Success(
        val searched: List<Ingredient>,
        val matches: List<MealMatch>,
        val categories: List<String>,
        val filter: ResultsFilter,
        val isPartial: Boolean,
        val isOffline: Boolean,
        val isListChanged: Boolean,
        val favoriteIds: Set<String>,
        val message: UserMessage?
    ) : ResultsUiState

    data class Empty(val reason: EmptyReason) : ResultsUiState

    /** Erreur du service ou inconnue ; l'absence de connexion passe par les favoris (B-09). */
    data object Error : ResultsUiState
}
