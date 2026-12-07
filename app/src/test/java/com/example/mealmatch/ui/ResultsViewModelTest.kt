package com.example.mealmatch.ui

import com.example.mealmatch.R
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.testMeal
import com.example.mealmatch.domain.usecase.FindMealsUseCase
import com.example.mealmatch.ui.results.EmptyReason
import com.example.mealmatch.ui.results.ResultsUiState
import com.example.mealmatch.ui.results.ResultsViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Transitions de Résultats : recherche, filtres, hors connexion, favoris et « Undo ». */
@OptIn(ExperimentalCoroutinesApi::class)
class ResultsViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val selected = SelectedIngredients().apply { add(Ingredient("Rice")) }
    private val riceOnly = testMeal("1", "Rice", category = "Side")
    private val riceAndEgg = testMeal("2", "Rice", "Egg", category = "Dessert")

    private fun TestScope.viewModel(meals: FakeMeals, favorites: FakeFavorites = FakeFavorites()): ResultsViewModel {
        val viewModel = ResultsViewModel(
            FindMealsUseCase(meals, favorites),
            favorites,
            selected,
            CompletableDeferred(IngredientCatalog(listOf("Rice", "Egg")))
        )
        // L'état n'est calculé que s'il est observé, comme à l'écran.
        backgroundScope.launch(Dispatchers.Main) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val ResultsViewModel.success get() = uiState.value as ResultsUiState.Success

    @Test
    fun `search shows sorted results`() = runTest {
        val viewModel = viewModel(FakeMeals(listOf(riceAndEgg, riceOnly)))
        assertEquals(listOf("1", "2"), viewModel.success.matches.map { it.meal.id })
        assertEquals(listOf("Dessert", "Side"), viewModel.success.categories)
        assertFalse(viewModel.success.isOffline)
    }

    @Test
    fun `without ingredients the screen asks to edit the list`() = runTest {
        selected.clear()
        val meals = FakeMeals()
        assertEquals(ResultsUiState.Empty(EmptyReason.NO_INGREDIENTS), viewModel(meals).uiState.value)
        assertEquals(0, meals.filterCalls)
    }

    @Test
    fun `long search offers to cancel`() = runTest {
        val viewModel = viewModel(FakeMeals(listOf(riceOnly), delayMillis = 15_000))
        assertEquals(ResultsUiState.Loading(1, isLong = false), viewModel.uiState.value)
        advanceTimeBy(ResultsViewModel.LONG_SEARCH_MILLIS + 1)
        assertEquals(ResultsUiState.Loading(1, isLong = true), viewModel.uiState.value)
        advanceUntilIdle()
        advanceTimeBy(10_000)
        assertTrue(viewModel.uiState.value is ResultsUiState.Success)
    }

    @Test
    fun `service error then try again`() = runTest {
        val meals = FakeMeals(listOf(riceOnly), error = DomainError.SERVICE)
        val viewModel = viewModel(meals)
        assertEquals(ResultsUiState.Error, viewModel.uiState.value)

        meals.error = null
        viewModel.onSearchAgain()
        assertEquals(1, viewModel.success.matches.size)
    }

    @Test
    fun `no match is empty`() = runTest {
        assertEquals(ResultsUiState.Empty(EmptyReason.NO_MATCH), viewModel(FakeMeals()).uiState.value)
    }

    @Test
    fun `offline search uses the favorites`() = runTest {
        val meals = FakeMeals(error = DomainError.NO_CONNECTION)
        assertEquals(ResultsUiState.Empty(EmptyReason.NO_MATCH_OFFLINE), viewModel(meals).uiState.value)

        val viewModel = viewModel(meals, FakeFavorites(listOf(FavoriteMeal(riceOnly, 5))))
        assertTrue(viewModel.success.isOffline)
        assertEquals(listOf("1"), viewModel.success.matches.map { it.meal.id })
    }

    @Test
    fun `filters never call the source again`() = runTest {
        val meals = FakeMeals(listOf(riceOnly, riceAndEgg))
        val viewModel = viewModel(meals)
        val calls = meals.filterCalls

        viewModel.onCategoryChange("Dessert")
        assertEquals(listOf("2"), viewModel.success.matches.map { it.meal.id })
        viewModel.onMinScoreChange(100)
        assertEquals(ResultsUiState.Empty(EmptyReason.NO_MATCH_WITH_FILTERS), viewModel.uiState.value)
        viewModel.onResetFilters()
        assertEquals(2, viewModel.success.matches.size)
        assertEquals(calls, meals.filterCalls)
    }

    @Test
    fun `changed list shows the banner until the update`() = runTest {
        val viewModel = viewModel(FakeMeals(listOf(riceAndEgg)))
        assertFalse(viewModel.success.isListChanged)
        selected.add(Ingredient("Egg"))
        assertTrue(viewModel.success.isListChanged)

        viewModel.onSearchAgain()
        assertFalse(viewModel.success.isListChanged)
        assertEquals(100, viewModel.success.matches.single().score?.percent)
    }

    @Test
    fun `heart adds then removes and undo keeps the original date`() = runTest {
        val favorites = FakeFavorites()
        val viewModel = viewModel(FakeMeals(listOf(riceOnly)), favorites)

        viewModel.onToggleFavorite(riceOnly)
        assertEquals(setOf("1"), viewModel.success.favoriteIds)
        assertEquals(R.string.favorite_added, viewModel.success.message?.textRes)
        val original = favorites.stored.value.single()

        viewModel.onToggleFavorite(riceOnly)
        assertTrue(viewModel.success.favoriteIds.isEmpty())
        val undo = viewModel.success.message?.undo
        assertNotNull(undo)

        viewModel.onMessageShown()
        assertNull(viewModel.success.message)
        viewModel.onUndoRemoval(undo!!)
        assertEquals(original, favorites.stored.value.single())
    }

    @Test
    fun `failed write keeps the heart unchanged`() = runTest {
        val viewModel = viewModel(FakeMeals(listOf(riceOnly)), FakeFavorites(writesFail = true))
        viewModel.onToggleFavorite(riceOnly)
        assertTrue(viewModel.success.favoriteIds.isEmpty())
        assertEquals(R.string.favorite_save_failed, viewModel.success.message?.textRes)
    }
}
