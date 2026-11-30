package com.example.mealmatch.domain.model

data class Meal(
    val id: String,
    val name: String,
    val category: String?,
    val area: String?,
    val instructions: String,
    val thumbnailUrl: String,
    val tags: List<String>,
    val youtubeUrl: String?,
    val sourceUrl: String?,
    val ingredients: List<MealIngredient>
) {
    val instructionSteps: List<String>
        get() = instructions
            .split("\r\n", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.matches(Regex("""^(step\s*)?\d+[.:]?$""", RegexOption.IGNORE_CASE)) }

    val ingredientCount: Int
        get() = ingredients.size
}
