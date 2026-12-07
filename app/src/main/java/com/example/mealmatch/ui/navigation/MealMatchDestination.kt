package com.example.mealmatch.ui.navigation

/**
 * Routes du graphe de navigation.
 * Trois onglets (Home, Favorites, Settings) ; Results et Detail sont des écrans de profondeur.
 * Le Détail ne reçoit que l'identifiant de la recette.
 */
object MealMatchDestination {
    const val HOME = "home"
    const val RESULTS = "results"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"

    const val DETAIL_ARG_MEAL_ID = "mealId"
    const val DETAIL = "detail/{$DETAIL_ARG_MEAL_ID}"

    /** Route du Détail pour une recette donnée. */
    fun detail(mealId: String): String = "detail/$mealId"
}
