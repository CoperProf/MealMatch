package com.example.mealmatch.ui.home

import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.Ingredient

/** Les quatre états exclusifs de l'Accueil (phase 8, 3). */
enum class HomeStatus { LOADING, EMPTY, SUCCESS, ERROR }

enum class CatalogStatus { LOADING, READY, FAILED }

/** Retour affiché sous le champ après un ajout refusé (RE-06). */
sealed interface InputFeedback {
    data object InvalidFormat : InputFeedback
    data class Unknown(val input: String) : InputFeedback
    data class Duplicate(val name: String) : InputFeedback
}

data class HomeUiState(
    val catalogStatus: CatalogStatus = CatalogStatus.LOADING,
    val ingredients: List<Ingredient> = emptyList(),
    val input: String = "",
    val suggestions: List<Ingredient> = emptyList(),
    val shortcuts: List<Ingredient> = emptyList(),
    val feedback: InputFeedback? = null
) {
    val status: HomeStatus
        get() = when {
            catalogStatus == CatalogStatus.LOADING -> HomeStatus.LOADING
            catalogStatus == CatalogStatus.FAILED -> HomeStatus.ERROR
            ingredients.isEmpty() -> HomeStatus.EMPTY
            else -> HomeStatus.SUCCESS
        }

    val isListFull: Boolean
        get() = ingredients.size >= SelectedIngredients.MAX_INGREDIENTS

    /** RE-04 : pas d'ajout tant que le catalogue n'est pas prêt. */
    val canAdd: Boolean
        get() = catalogStatus == CatalogStatus.READY && !isListFull

    /** RE-05 : au moins un ingrédient pour chercher (D-085). */
    val canSearch: Boolean
        get() = status == HomeStatus.SUCCESS
}
