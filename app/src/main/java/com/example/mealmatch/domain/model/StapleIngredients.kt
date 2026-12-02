package com.example.mealmatch.domain.model

/**
 * Ingrédients de base présumés possédés, regroupés en familles (D-076, Q-069).
 * Comptés comme possédés et conservés dans le total du score.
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

    private val keys: Set<String> =
        families.values.flatten().map { Ingredient(it).key }.toSet()

    fun isStaple(ingredient: Ingredient): Boolean = ingredient.key in keys
}
