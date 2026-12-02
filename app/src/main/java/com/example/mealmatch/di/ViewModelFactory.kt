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

/** Création à la main des ViewModels, à partir du conteneur (D-102). */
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

private val CreationExtras.container: AppContainer
    get() = (this[APPLICATION_KEY] as MealMatchApp).container
