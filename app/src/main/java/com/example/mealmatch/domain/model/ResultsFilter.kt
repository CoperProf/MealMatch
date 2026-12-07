package com.example.mealmatch.domain.model

/**
 * Filtres de l'écran Résultats. Une valeur null signifie « Any » (pas de filtre).
 * Le filtrage se fait sur les recettes déjà chargées : il ne refait aucun appel réseau.
 */
data class ResultsFilter(
    val category: String? = null,
    val minScore: Int? = null
) {
    /** Vrai si au moins un filtre est choisi. */
    val isActive: Boolean
        get() = category != null || minScore != null

    /** Garde les recettes de la catégorie choisie dont le pourcentage atteint au moins le minimum. */
    fun apply(matches: List<MealMatch>): List<MealMatch> =
        matches.filter { match ->
            val categoryOk = category == null || match.meal.category == category
            val scoreOk = minScore == null || (match.score?.percent ?: 0) >= minScore
            categoryOk && scoreOk
        }

    companion object {
        /** Valeurs proposées dans le menu « Min. match », en plus de « Any ». */
        val MIN_SCORE_OPTIONS = listOf(40, 60, 80, 100)

        /** Catégories proposées dans le menu : uniquement celles présentes dans les résultats. */
        fun categoriesOf(matches: List<MealMatch>): List<String> =
            matches.mapNotNull { it.meal.category }
                .distinct()
                .sortedBy { it.lowercase() }
    }
}
