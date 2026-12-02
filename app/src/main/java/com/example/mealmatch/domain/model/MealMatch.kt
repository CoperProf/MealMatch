package com.example.mealmatch.domain.model

/** Statut d'une ligne de recette pour l'utilisateur (trois groupes du Détail). */
enum class IngredientStatus {
    OWNED,
    ASSUMED,
    MISSING
}

data class MatchedIngredient(
    val line: MealIngredient,
    val status: IngredientStatus
)

/**
 * Une recette associée à son score et au statut de chacune de ses lignes.
 * score est nul quand la recette n'a aucun ingrédient exploitable (RM-09).
 */
data class MealMatch(
    val meal: Meal,
    val score: MatchScore?,
    val lines: List<MatchedIngredient>
)
