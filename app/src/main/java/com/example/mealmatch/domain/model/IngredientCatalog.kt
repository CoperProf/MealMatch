package com.example.mealmatch.domain.model

import com.example.mealmatch.domain.IngredientKey

/**
 * Un ingrédient du catalogue avec toutes les écritures qui ont la même clé.
 * Exemple : l'ingrédient « Chicken Breast » regroupe « Chicken Breast » et « Chicken Breasts ».
 */
data class IngredientGroup(
    val ingredient: Ingredient,
    val variants: List<String>
)

/**
 * Liste des ingrédients connus de TheMealDB, lue depuis un fichier fourni avec l'application.
 *
 * Elle sert à refuser les ingrédients inconnus, à proposer des suggestions pendant la frappe
 * et à savoir quelles écritures envoyer à l'API. Les noms sont regroupés par clé :
 * pour l'application, un groupe correspond à un seul ingrédient.
 */
class IngredientCatalog(names: List<String>) {

    /** Groupes triés par ordre alphabétique ; le nom affiché est la première écriture par ordre alphabétique. */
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

    /** Nombre d'ingrédients distincts (après regroupement). */
    val size: Int
        get() = groups.size

    /** Vrai si le fichier n'a pas pu être lu. */
    fun isEmpty(): Boolean = groups.isEmpty()

    /** Groupe qui correspond à un texte saisi, ou null si l'ingrédient est inconnu. */
    fun find(input: String): IngredientGroup? = groupsByKey[IngredientKey.of(input)]

    /**
     * Écritures à envoyer à l'API pour un ingrédient.
     * Le filtre de TheMealDB compare le nom exact : « Chicken Breast » et « Chicken Breasts » donnent
     * des recettes différentes, il faut donc interroger chaque écriture.
     */
    fun variantsOf(ingredient: Ingredient): List<String> =
        groupsByKey[ingredient.key]?.variants ?: listOf(ingredient.name)

    /**
     * Suggestions pendant la frappe : d'abord les ingrédients qui commencent par le texte,
     * puis ceux qui le contiennent ailleurs.
     */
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
        /** Nombre de suggestions affichées sous le champ. */
        const val DEFAULT_SUGGESTIONS = 6
        /** Catalogue vide, utilisé quand le fichier ne peut pas être lu. */
        val EMPTY = IngredientCatalog(emptyList())
    }
}
