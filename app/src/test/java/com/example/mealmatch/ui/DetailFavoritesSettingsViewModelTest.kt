package com.example.mealmatch.ui

import com.example.mealmatch.R
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.testMeal
import com.example.mealmatch.ui.detail.DetailError
import com.example.mealmatch.ui.detail.DetailUiState
import com.example.mealmatch.ui.detail.DetailViewModel
import com.example.mealmatch.ui.favorites.FavoritesUiState
import com.example.mealmatch.ui.favorites.FavoritesViewModel
import com.example.mealmatch.ui.settings.SettingsUiState
import com.example.mealmatch.ui.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Transitions de Détail, Favoris et Paramètres : chargement, score, favoris et thème. */
class DetailFavoritesSettingsViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val meal = testMeal("1", "Rice", "Egg")
    private val selected = SelectedIngredients()

    /** L'état n'est calculé que s'il est observé, comme à l'écran. */
    private fun TestScope.observe(flow: Flow<*>) {
        backgroundScope.launch(Dispatchers.Main) { flow.collect {} }
    }

    private fun TestScope.detail(meals: FakeMeals, favorites: FakeFavorites = FakeFavorites()) =
        DetailViewModel("1", meals, favorites, selected).also { observe(it.uiState) }

    private val DetailViewModel.success get() = uiState.value as DetailUiState.Success

    @Test
    fun `detail score follows the ingredient list`() = runTest {
        val viewModel = detail(FakeMeals(listOf(meal)))
        assertFalse(viewModel.success.hasActiveList)
        selected.add(Ingredient("Rice"))
        assertTrue(viewModel.success.hasActiveList)
        assertEquals(50, viewModel.success.match.score?.percent)
    }

    @Test
    fun `detail errors then try again`() = runTest {
        assertEquals(DetailUiState.Error(DetailError.NOT_FOUND), detail(FakeMeals()).uiState.value)

        val meals = FakeMeals(listOf(meal), error = DomainError.NO_CONNECTION)
        val viewModel = detail(meals)
        assertEquals(DetailUiState.Error(DetailError.NO_CONNECTION), viewModel.uiState.value)
        meals.error = null
        viewModel.loadMeal()
        assertEquals(meal, viewModel.success.match.meal)
    }

    @Test
    fun `detail adds at once but confirms the removal`() = runTest {
        val viewModel = detail(FakeMeals(listOf(meal)))
        viewModel.onFavoriteClick()
        assertTrue(viewModel.success.isFavorite)
        assertEquals(R.string.favorite_added, viewModel.success.message?.textRes)

        viewModel.onFavoriteClick()
        assertTrue(viewModel.success.isConfirmingRemoval)
        assertTrue(viewModel.success.isFavorite)
        viewModel.onDismissRemoval()
        assertTrue(viewModel.success.isFavorite)

        viewModel.onFavoriteClick()
        viewModel.onConfirmRemoval()
        assertFalse(viewModel.success.isFavorite)
        assertFalse(viewModel.success.isConfirmingRemoval)
    }

    @Test
    fun `favorites start loading then become empty`() = runTest {
        val viewModel = FavoritesViewModel(FakeFavorites())
        assertEquals(FavoritesUiState.Loading, viewModel.uiState.value)
        observe(viewModel.uiState)
        assertEquals(FavoritesUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `last favorite is removed only after confirmation`() = runTest {
        val favorite = FavoriteMeal(meal, savedAt = 1)
        val viewModel = FavoritesViewModel(FakeFavorites(listOf(favorite)))
        observe(viewModel.uiState)

        viewModel.onRemoveClick(favorite)
        assertEquals(FavoritesUiState.Success(listOf(favorite), favorite), viewModel.uiState.value)
        viewModel.onConfirmRemoval()
        assertEquals(FavoritesUiState.Empty, viewModel.uiState.value)
        assertEquals(R.string.favorite_removed, viewModel.message.value?.textRes)
        viewModel.onMessageShown()
        assertNull(viewModel.message.value)
    }

    @Test
    fun `chosen theme is saved and shown`() = runTest {
        val settings = FakeSettings()
        val viewModel = SettingsViewModel(settings)
        observe(viewModel.uiState)
        assertEquals(SettingsUiState.Success(ThemeMode.LIGHT), viewModel.uiState.value)
        viewModel.onThemeSelected(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, settings.settings.value.themeMode)
        assertEquals(SettingsUiState.Success(ThemeMode.DARK), viewModel.uiState.value)
    }
}
