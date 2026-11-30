package com.example.mealmatch.ui.navigation

/**
 * Routes du graphe de navigation (phase 4, 3.4 ; D-084).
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

    fun detail(mealId: String): String = "detail/$mealId"

    /** Onglets de la barre inférieure, dans l'ordre. La barre est masquée sur le Détail. */
    val bottomTabs = listOf(HOME, FAVORITES, SETTINGS)
}
