package com.example.mealmatch.domain.model

/** Statut d'un ingrédient de recette pour l'utilisateur ; le Détail les affiche en trois groupes. */
enum class IngredientStatus {
    /** Saisi par l'utilisateur. */
    OWNED,

    /** Ingrédient de base (eau, sel, poivre, huile), considéré comme disponible. */
    ASSUMED,

    /** À acheter. */
    MISSING
}

/** Une ligne de recette avec son statut. */
data class MatchedIngredient(
    val line: MealIngredient,
    val status: IngredientStatus
)

/**
 * Une recette avec son score et le statut de chacune de ses lignes.
 * score vaut null quand la recette n'a aucun ingrédient (le score n'aurait pas de sens).
 */
data class MealMatch(
    val meal: Meal,
    val score: MatchScore?,
    val lines: List<MatchedIngredient>
)
