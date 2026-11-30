package com.example.mealmatch.domain.model

/** Filtres actifs de l'écran Résultats (D-077). Null signifie « Any ». */
data class ResultsFilter(
    val category: String? = null,
    val minScore: Int? = null
) {
    val isActive: Boolean
        get() = category != null || minScore != null

    /** RM-13 : catégorie par égalité exacte ; score minimal = pourcentage supérieur ou égal au seuil. */
    fun apply(matches: List<MealMatch>): List<MealMatch> =
        matches.filter { match ->
            val categoryOk = category == null || match.meal.category == category
            val scoreOk = minScore == null || (match.score?.percent ?: 0) >= minScore
            categoryOk && scoreOk
        }

    companion object {
        /** Valeurs du menu de score minimal, en plus de « Any » (D-103). */
        val MIN_SCORE_OPTIONS = listOf(40, 60, 80, 100)

        /** Catégories du menu, déduites des résultats affichés (phase 4, 4.7). */
        fun categoriesOf(matches: List<MealMatch>): List<String> =
            matches.mapNotNull { it.meal.category }
                .distinct()
                .sortedBy { it.lowercase() }
    }
}
