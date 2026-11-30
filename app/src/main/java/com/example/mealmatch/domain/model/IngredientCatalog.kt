package com.example.mealmatch.domain.model

import com.example.mealmatch.domain.IngredientKey

/**
 * Un ingrédient du catalogue et toutes ses variantes de même clé
 * (par exemple « Chicken Breast » et « Chicken Breasts »).
 */
data class IngredientGroup(
    val ingredient: Ingredient,
    val variants: List<String>
)

/**
 * Catalogue des ingrédients connus, chargé depuis un fichier local en anglais (D-099).
 * Les noms sont regroupés par clé : un groupe = un ingrédient pour l'application (Q-068).
 */
class IngredientCatalog(names: List<String>) {

    val groups: List<IngredientGroup> = names
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .groupBy { IngredientKey.of(it) }
        .filterKeys { it.isNotEmpty() }
        .map { (_, variants) ->
            val sorted = variants.distinct().sortedBy { it.lowercase() }
            IngredientGroup(ingredient = Ingredient(sorted.first()), variants = sorted)
        }
        .sortedBy { it.ingredient.name.lowercase() }

    private val groupsByKey: Map<String, IngredientGroup> =
        groups.associateBy { it.ingredient.key }

    val size: Int
        get() = groups.size

    fun isEmpty(): Boolean = groups.isEmpty()

    /** Ingrédient reconnu pour un texte saisi, ou null s'il est inconnu (D-079). */
    fun find(input: String): IngredientGroup? = groupsByKey[IngredientKey.of(input)]

    /** Noms à envoyer à la source pour un ingrédient : un appel par variante (phase 6, 4.8). */
    fun variantsOf(ingredient: Ingredient): List<String> =
        groupsByKey[ingredient.key]?.variants ?: listOf(ingredient.name)

    /** Suggestions pendant la saisie (D-086) : d'abord les noms qui commencent par le texte. */
    fun suggest(input: String, limit: Int = DEFAULT_SUGGESTIONS): List<Ingredient> {
        val query = IngredientKey.of(input)
        if (query.isEmpty()) return emptyList()
        val startsWith = groups.filter { it.ingredient.key.startsWith(query) }
        val contains = groups.filter {
            !it.ingredient.key.startsWith(query) && it.ingredient.key.contains(query)
        }
        return (startsWith + contains).take(limit).map { it.ingredient }
    }

    companion object {
        const val DEFAULT_SUGGESTIONS = 6
        val EMPTY = IngredientCatalog(emptyList())
    }
}
