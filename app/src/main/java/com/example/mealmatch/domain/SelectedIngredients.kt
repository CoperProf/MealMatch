package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Résultat d'un ajout d'ingrédient (RM-14). */
sealed interface AddIngredientResult {
    data class Added(val ingredient: Ingredient) : AddIngredientResult
    data object Blank : AddIngredientResult
    data object Unknown : AddIngredientResult
    data object Duplicate : AddIngredientResult
    data object LimitReached : AddIngredientResult
}

/**
 * Liste des ingrédients de l'utilisateur (D-100) : objet en mémoire, partagé entre
 * Accueil, Résultats et Détail, exposé en flux. Vidée à la fermeture de l'application (D-082).
 */
class SelectedIngredients {

    private val _items = MutableStateFlow<List<Ingredient>>(emptyList())
    val items: StateFlow<List<Ingredient>> = _items.asStateFlow()

    /** Ajout d'un texte saisi : refusé s'il est vide, inconnu, en double ou au-delà de 20 (D-078, D-079). */
    fun add(input: String, catalog: IngredientCatalog): AddIngredientResult {
        if (input.isBlank()) return AddIngredientResult.Blank
        val ingredient = catalog.find(input)?.ingredient ?: return AddIngredientResult.Unknown

        var result: AddIngredientResult = AddIngredientResult.Added(ingredient)
        _items.update { current ->
            when {
                ingredient in current -> {
                    result = AddIngredientResult.Duplicate
                    current
                }
                current.size >= MAX_INGREDIENTS -> {
                    result = AddIngredientResult.LimitReached
                    current
                }
                else -> {
                    result = AddIngredientResult.Added(ingredient)
                    current + ingredient
                }
            }
        }
        return result
    }

    fun remove(ingredient: Ingredient) {
        _items.update { current -> current - ingredient }
    }

    fun clear() {
        _items.value = emptyList()
    }

    companion object {
        /** D-078 : de 1 à 20 ingrédients. */
        const val MAX_INGREDIENTS = 20
    }
}
