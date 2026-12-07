package com.example.mealmatch.ui.home

import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.Ingredient

/** État général de l'accueil, déduit du catalogue et de la liste. */
enum class HomeStatus { LOADING, EMPTY, SUCCESS, ERROR }

/** Chargement du catalogue local, nécessaire pour valider la saisie. */
enum class CatalogStatus { LOADING, READY, FAILED }

/** Raison pour laquelle le dernier ajout a été refusé, affichée sous le champ. */
sealed interface InputFeedback {
    /** Le texte contient des caractères non autorisés. */
    data object InvalidFormat : InputFeedback
    /** Le nom n'existe pas dans le catalogue. */
    data class Unknown(val input: String) : InputFeedback
    /** L'ingrédient est déjà dans la liste. */
    data class Duplicate(val name: String) : InputFeedback
}

/** Tout ce que l'écran d'accueil affiche, dans un seul objet immuable. */
data class HomeUiState(
    val catalogStatus: CatalogStatus = CatalogStatus.LOADING,
    val ingredients: List<Ingredient> = emptyList(),
    val input: String = "",
    val suggestions: List<Ingredient> = emptyList(),
    val shortcuts: List<Ingredient> = emptyList(),
    val feedback: InputFeedback? = null
) {
    /** État général, calculé à partir des autres champs. */
    val status: HomeStatus
        get() = when {
            catalogStatus == CatalogStatus.LOADING -> HomeStatus.LOADING
            catalogStatus == CatalogStatus.FAILED -> HomeStatus.ERROR
            ingredients.isEmpty() -> HomeStatus.EMPTY
            else -> HomeStatus.SUCCESS
        }

    /** Vrai quand le nombre maximal d'ingrédients est atteint. */
    val isListFull: Boolean
        get() = ingredients.size >= SelectedIngredients.MAX_INGREDIENTS

    /** Ajout possible seulement si le catalogue est chargé et la liste pas encore pleine. */
    val canAdd: Boolean
        get() = catalogStatus == CatalogStatus.READY && !isListFull

    /** Recherche possible dès qu'il y a au moins un ingrédient. */
    val canSearch: Boolean
        get() = status == HomeStatus.SUCCESS
}
