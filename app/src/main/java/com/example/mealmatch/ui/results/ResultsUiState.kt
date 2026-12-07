package com.example.mealmatch.ui.results

import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.MealMatch
import com.example.mealmatch.domain.model.ResultsFilter
import com.example.mealmatch.ui.components.UserMessage

/** Raisons d'une liste vide ; chacune a son message et ses actions. */
enum class EmptyReason {
    /** Aucun ingrédient (par exemple liste perdue après la fermeture de l'application par le système). */
    NO_INGREDIENTS,
    NO_MATCH,
    NO_MATCH_WITH_FILTERS,

    /** Sans connexion, et aucun favori ne contient ces ingrédients. */
    NO_MATCH_OFFLINE
}

/** États possibles de l'écran Résultats ; un seul à la fois. */
sealed interface ResultsUiState {

    /** isLong : plus de 10 secondes d'attente, l'écran propose d'annuler. */
    data class Loading(val ingredientCount: Int, val isLong: Boolean = false) : ResultsUiState

    /** Recettes trouvées, avec les informations des bannières (partiel, hors connexion, liste modifiée). */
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

    /** Aucune recette à afficher. */
    data class Empty(val reason: EmptyReason) : ResultsUiState

    /** Erreur du service ou inconnue. Sans connexion, on cherche dans les favoris au lieu d'afficher une erreur. */
    data object Error : ResultsUiState
}
