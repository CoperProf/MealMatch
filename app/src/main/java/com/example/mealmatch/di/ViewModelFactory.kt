package com.example.mealmatch.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mealmatch.MealMatchApp
import com.example.mealmatch.ui.detail.DetailViewModel
import com.example.mealmatch.ui.favorites.FavoritesViewModel
import com.example.mealmatch.ui.home.HomeViewModel
import com.example.mealmatch.ui.navigation.MealMatchDestination
import com.example.mealmatch.ui.results.ResultsViewModel
import com.example.mealmatch.ui.settings.SettingsViewModel

/**
 * Fabrique de tous les ViewModels de l'application : chaque initializer reçoit ses dépendances
 * depuis le conteneur de MealMatchApp.
 */
val MealMatchViewModelFactory = viewModelFactory {
    initializer {
        HomeViewModel(container.selectedIngredients, container.ingredientCatalog, createSavedStateHandle())
    }
    initializer {
        ResultsViewModel(
            findMeals = container.findMealsUseCase,
            favoritesRepository = container.favoritesRepository,
            selectedIngredients = container.selectedIngredients,
            ingredientCatalog = container.ingredientCatalog
        )
    }
    initializer {
        DetailViewModel(
            // L'argument de navigation survit à la mort du processus.
            mealId = createSavedStateHandle()[MealMatchDestination.DETAIL_ARG_MEAL_ID] ?: "",
            mealRepository = container.mealRepository,
            favoritesRepository = container.favoritesRepository,
            selectedIngredients = container.selectedIngredients
        )
    }
    initializer { FavoritesViewModel(container.favoritesRepository) }
    initializer { SettingsViewModel(container.settingsRepository) }
}

/** Raccourci pour retrouver le conteneur depuis l'application qui crée le ViewModel. */
private val CreationExtras.container: AppContainer
    get() = (this[APPLICATION_KEY] as MealMatchApp).container
