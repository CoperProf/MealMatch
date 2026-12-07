package com.example.mealmatch.ui

import androidx.lifecycle.SavedStateHandle
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.ui.home.HomeStatus
import com.example.mealmatch.ui.home.HomeViewModel
import com.example.mealmatch.ui.home.InputFeedback
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Transitions de l'accueil : catalogue, saisie, suggestions et retours d'erreur. */
class HomeViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val catalog = IngredientCatalog(listOf("Egg", "Eggs", "Flour", "Butter") + (1..20).map { "Item$it" })
    private val selected = SelectedIngredients()

    private fun viewModel(
        catalogSource: CompletableDeferred<IngredientCatalog> = CompletableDeferred(catalog),
        savedState: SavedStateHandle = SavedStateHandle()
    ) = HomeViewModel(selected, catalogSource, savedState)

    @Test
    fun `starts loading then becomes empty when the catalog is ready`() {
        val source = CompletableDeferred<IngredientCatalog>()
        val viewModel = viewModel(source)
        assertEquals(HomeStatus.LOADING, viewModel.uiState.value.status)
        assertFalse(viewModel.uiState.value.canAdd)

        source.complete(catalog)
        assertEquals(HomeStatus.EMPTY, viewModel.uiState.value.status)
        assertTrue(viewModel.uiState.value.canAdd)
        assertFalse(viewModel.uiState.value.canSearch)
    }

    @Test
    fun `unreadable catalog is an error`() {
        val viewModel = viewModel(CompletableDeferred(IngredientCatalog.EMPTY))
        assertEquals(HomeStatus.ERROR, viewModel.uiState.value.status)
        assertFalse(viewModel.uiState.value.canAdd)
    }

    @Test
    fun `valid input is added and clears the field`() {
        val viewModel = viewModel()
        viewModel.onInputChange("eggs")
        assertEquals(listOf("Egg"), viewModel.uiState.value.suggestions.map { it.name })

        viewModel.onAddInput()
        val state = viewModel.uiState.value
        assertEquals(HomeStatus.SUCCESS, state.status)
        assertEquals("", state.input)
        assertTrue(state.suggestions.isEmpty())
        assertTrue(state.canSearch)
    }

    @Test
    fun `added ingredient leaves the shortcuts and comes back when removed`() {
        val viewModel = viewModel()
        val egg = viewModel.uiState.value.shortcuts.first { it.name == "Egg" }
        viewModel.onAddIngredient(egg)
        assertFalse(egg in viewModel.uiState.value.shortcuts)

        viewModel.onRemoveIngredient(egg)
        assertTrue(egg in viewModel.uiState.value.shortcuts)
        assertEquals(HomeStatus.EMPTY, viewModel.uiState.value.status)
    }

    @Test
    fun `refused inputs keep the text and explain why`() {
        val viewModel = viewModel()
        viewModel.onInputChange("Unicorn")
        viewModel.onAddInput()
        assertEquals(InputFeedback.Unknown("Unicorn"), viewModel.uiState.value.feedback)
        assertEquals("Unicorn", viewModel.uiState.value.input)

        viewModel.onInputChange("???")
        assertNull(viewModel.uiState.value.feedback)
        viewModel.onAddInput()
        assertEquals(InputFeedback.InvalidFormat, viewModel.uiState.value.feedback)

        viewModel.onInputChange("Egg")
        viewModel.onAddInput()
        viewModel.onInputChange("EGGS")
        viewModel.onAddInput()
        assertEquals(InputFeedback.Duplicate("Egg"), viewModel.uiState.value.feedback)
        assertEquals(1, viewModel.uiState.value.ingredients.size)
    }

    @Test
    fun `full list blocks new ingredients`() {
        val viewModel = viewModel()
        (1..20).forEach {
            viewModel.onInputChange("Item$it")
            viewModel.onAddInput()
        }
        assertTrue(viewModel.uiState.value.isListFull)
        assertFalse(viewModel.uiState.value.canAdd)
    }

    @Test
    fun `typed text is restored after process death`() {
        val savedState = SavedStateHandle()
        viewModel(savedState = savedState).onInputChange("Flo")

        val restored = viewModel(savedState = savedState).uiState.value
        assertEquals("Flo", restored.input)
        assertEquals(listOf("Flour"), restored.suggestions.map { it.name })
    }
}
