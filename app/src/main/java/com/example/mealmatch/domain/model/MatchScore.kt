package com.example.mealmatch.domain.model

/**
 * Score de compatibilité d'une recette. Il n'est jamais enregistré : il est recalculé à chaque
 * affichage, car il dépend de la liste d'ingrédients du moment.
 *
 * @property owned ingrédients possédés (saisis + ingrédients de base)
 * @property total ingrédients distincts de la recette
 */
data class MatchScore(
    val owned: Int,
    val total: Int
) {
    init {
        require(total > 0) { "A score needs at least one ingredient" }
        require(owned in 0..total) { "Owned must be between 0 and total" }
    }

    /**
     * Pourcentage arrondi à l'entier le plus proche, la moitié vers le haut (2 sur 3 donne 67).
     * Calcul en entiers pour éviter les erreurs d'arrondi des nombres à virgule.
     */
    val percent: Int
        get() = (owned * 200 + total) / (total * 2)

    /** Niveau affiché avec le score, ou null pour 0 %. */
    val level: ScoreLevel?
        get() = ScoreLevel.fromPercent(percent)
}

/** Les quatre niveaux affichés à côté du pourcentage, pour le rendre lisible d'un coup d'œil. */
enum class ScoreLevel {
    COMPLETE,
    ALMOST_READY,
    SOME_MISSING,
    MANY_MISSING;

    companion object {
        /** 100 % : complet ; 75 à 99 : presque prêt ; 40 à 74 : il en manque ; 1 à 39 : il en manque beaucoup. */
        fun fromPercent(percent: Int): ScoreLevel? = when {
            percent >= 100 -> COMPLETE
            percent >= 75 -> ALMOST_READY
            percent >= 40 -> SOME_MISSING
            percent >= 1 -> MANY_MISSING
            else -> null
        }
    }
}
