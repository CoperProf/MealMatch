package com.example.mealmatch.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mealmatch.R
import com.example.mealmatch.di.MealMatchViewModelFactory
import com.example.mealmatch.ui.detail.DetailRoute
import com.example.mealmatch.ui.favorites.FavoritesRoute
import com.example.mealmatch.ui.home.HomeRoute
import com.example.mealmatch.ui.results.ResultsRoute
import com.example.mealmatch.ui.settings.SettingsRoute

/**
 * Graphe de navigation et barre inférieure. Les écrans reçoivent des fonctions de navigation en
 * paramètres : aucun ViewModel ne connaît la navigation.
 */
@Composable
fun MealMatchNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            // Masquée sur le Détail, et tant que la première destination n'est pas connue.
            if (currentRoute != null && currentRoute != MealMatchDestination.DETAIL) {
                BottomBar(currentRoute = currentRoute, onTabClick = { navController.openTab(it, currentRoute) })
            }
        },
        // Chaque écran gère ses propres marges système : ici, seule la barre inférieure compte.
        contentWindowInsets = WindowInsets(0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MealMatchDestination.HOME,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(MealMatchDestination.HOME) {
                HomeRoute(
                    viewModel = viewModel(factory = MealMatchViewModelFactory),
                    onFindRecipes = {
                        navController.navigate(MealMatchDestination.RESULTS) { launchSingleTop = true }
                    }
                )
            }
            composable(MealMatchDestination.RESULTS) {
                ResultsRoute(
                    viewModel = viewModel(factory = MealMatchViewModelFactory),
                    onBack = navController::backToHome,
                    onOpenMeal = navController::openMeal,
                    onViewFavorites = {
                        navController.openTab(MealMatchDestination.FAVORITES, MealMatchDestination.RESULTS)
                    }
                )
            }
            composable(MealMatchDestination.FAVORITES) {
                FavoritesRoute(
                    viewModel = viewModel(factory = MealMatchViewModelFactory),
                    onOpenMeal = navController::openMeal,
                    onFindRecipes = navController::backToHome
                )
            }
            composable(MealMatchDestination.SETTINGS) {
                SettingsRoute(viewModel = viewModel(factory = MealMatchViewModelFactory))
            }
            composable(
                route = MealMatchDestination.DETAIL,
                arguments = listOf(
                    navArgument(MealMatchDestination.DETAIL_ARG_MEAL_ID) { type = NavType.StringType }
                )
            ) {
                DetailRoute(
                    viewModel = viewModel(factory = MealMatchViewModelFactory),
                    // Retour vers l'écran d'origine (Résultats ou Favoris).
                    onBack = { navController.popBackStack() },
                    onGoHome = navController::backToHome
                )
            }
        }
    }
}

/** Ouvre le Détail d'une recette ; un double toucher n'empile pas deux fois le même écran. */
private fun NavController.openMeal(mealId: String) {
    navigate(MealMatchDestination.detail(mealId)) { launchSingleTop = true }
}

/** L'Accueil est toujours au bas de la pile. */
private fun NavController.backToHome() {
    popBackStack(MealMatchDestination.HOME, inclusive = false)
}

/** Change d'onglet en gardant l'état de celui qu'on quitte (par exemple une recherche en cours). */
private fun NavController.openTab(tab: String, currentRoute: String) {
    when {
        tab == currentRoute -> Unit
        // « Home » est déjà l'onglet actif pendant les Résultats : le toucher ramène à l'Accueil.
        tab == MealMatchDestination.HOME && currentRoute == MealMatchDestination.RESULTS -> backToHome()
        else -> navigate(tab) {
            popUpTo(MealMatchDestination.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
}

/** Les trois onglets de la barre inférieure. */
private enum class BottomTab(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    HOME(MealMatchDestination.HOME, R.string.tab_home, R.drawable.ic_home),
    FAVORITES(MealMatchDestination.FAVORITES, R.string.tab_favorites, R.drawable.ic_favorite),
    SETTINGS(MealMatchDestination.SETTINGS, R.string.tab_settings, R.drawable.ic_settings)
}

/** Barre inférieure ; l'onglet sélectionné suit l'écran affiché. */
@Composable
private fun BottomBar(currentRoute: String, onTabClick: (String) -> Unit) {
    // Résultats fait partie de l'onglet Home : cet onglet reste sélectionné.
    val activeRoute = if (currentRoute == MealMatchDestination.RESULTS) MealMatchDestination.HOME else currentRoute
    NavigationBar {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab.route == activeRoute,
                onClick = { onTabClick(tab.route) },
                icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                label = { Text(stringResource(tab.labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
