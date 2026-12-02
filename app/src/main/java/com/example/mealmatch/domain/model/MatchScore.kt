package com.example.mealmatch.domain.model

/**
 * Résultat du calcul du score (RM-06 à RM-10). Jamais conservé, recalculé à l'affichage.
 * owned = ingrédients saisis + présumés ; total = ingrédients distincts de la recette.
 */
data class MatchScore(
    val owned: Int,
    val total: Int
) {
    init {
        require(total > 0) { "A score needs at least one ingredient" }
        require(owned in 0..total) { "Owned must be between 0 and total" }
    }

    /** Arrondi à l'entier le plus proche, moitié vers le haut (RM-08). */
    val percent: Int
        get() = (owned * 200 + total) / (total * 2)

    val level: ScoreLevel?
        get() = ScoreLevel.fromPercent(percent)
}

/** Les quatre niveaux affichés (D-080, RM-10). */
enum class ScoreLevel {
    COMPLETE,
    ALMOST_READY,
    SOME_MISSING,
    MANY_MISSING;

    companion object {
        fun fromPercent(percent: Int): ScoreLevel? = when {
            percent >= 100 -> COMPLETE
            percent >= 75 -> ALMOST_READY
            percent >= 40 -> SOME_MISSING
            percent >= 1 -> MANY_MISSING
            else -> null
        }
    }
}
