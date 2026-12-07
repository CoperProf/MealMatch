package com.example.mealmatch.domain.model

/**
 * Ingrédients de base que l'on suppose présents dans toute cuisine : eau, sel, poivre et huile.
 * Ils comptent comme possédés dans le score, sans que l'utilisateur ait à les saisir.
 * Chaque famille regroupe les écritures rencontrées dans TheMealDB.
 */
object StapleIngredients {

    val families: Map<String, List<String>> = mapOf(
        "Water" to listOf("Water", "Cold Water"),
        "Salt" to listOf("Salt", "Sea Salt", "Kosher Salt"),
        "Pepper" to listOf("Pepper", "Black Pepper"),
        "Oil" to listOf(
            "Oil",
            "Olive Oil",
            "Vegetable Oil",
            "Sunflower Oil",
            "Rapeseed Oil",
            "Canola Oil",
            "Extra Virgin Olive Oil"
        )
    )

    /** Clés de toutes les écritures, calculées une fois pour une recherche rapide. */
    private val keys: Set<String> =
        families.values.flatten().map { Ingredient(it).key }.toSet()

    /** Vrai si l'ingrédient fait partie des ingrédients de base. */
    fun isStaple(ingredient: Ingredient): Boolean = ingredient.key in keys
}
