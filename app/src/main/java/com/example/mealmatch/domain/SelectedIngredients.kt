package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Résultat d'une tentative d'ajout : l'écran affiche un message différent selon le cas. */
sealed interface AddIngredientResult {
    data class Added(val ingredient: Ingredient) : AddIngredientResult
    data object Blank : AddIngredientResult
    data object InvalidFormat : AddIngredientResult
    data object Unknown : AddIngredientResult
    data object Duplicate : AddIngredientResult
    data object LimitReached : AddIngredientResult
}

/**
 * Liste des ingrédients que l'utilisateur possède.
 *
 * Une seule instance existe pour toute l'application : l'Accueil la modifie, les Résultats et le Détail
 * la lisent pour calculer les scores. Elle est exposée en StateFlow, donc chaque écran se met à jour
 * dès qu'elle change. Elle reste en mémoire et se vide quand l'application est fermée.
 */
class SelectedIngredients {

    private val _items = MutableStateFlow<List<Ingredient>>(emptyList())
    val items: StateFlow<List<Ingredient>> = _items.asStateFlow()

    /**
     * Ajoute un ingrédient tapé par l'utilisateur. Les vérifications se font dans cet ordre :
     * texte vide, format de la clé, ingrédient connu du catalogue, doublon, puis limite de 20.
     * L'ingrédient ajouté prend le nom du catalogue (« eggs » devient « Egg »).
     */
    fun add(input: String, catalog: IngredientCatalog): AddIngredientResult {
        if (input.isBlank()) return AddIngredientResult.Blank
        if (!IngredientKey.isValid(IngredientKey.of(input))) return AddIngredientResult.InvalidFormat
        val ingredient = catalog.find(input)?.ingredient ?: return AddIngredientResult.Unknown
        return add(ingredient)
    }

    /**
     * Ajoute un ingrédient déjà reconnu (suggestion ou raccourci touché).
     * La vérification et l'ajout se font dans un seul update, pour rester justes même en cas d'appels rapprochés.
     */
    fun add(ingredient: Ingredient): AddIngredientResult {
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

    /** Retire un ingrédient de la liste ; ne fait rien s'il n'y est pas. */
    fun remove(ingredient: Ingredient) {
        _items.update { current -> current - ingredient }
    }

    /** Vide toute la liste. */
    fun clear() {
        _items.value = emptyList()
    }

    companion object {
        /** Nombre maximal d'ingrédients : au-delà, la recherche demanderait trop d'appels réseau. */
        const val MAX_INGREDIENTS = 20
    }
}
