package com.example.mealmatch.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmatch.domain.AddIngredientResult
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.model.IngredientShortcuts
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Accueil : saisie des ingrédients. Le texte en cours de saisie vit ici (B-02) et survit
 * à la mort du processus grâce au SavedStateHandle.
 */
class HomeViewModel(
    private val selectedIngredients: SelectedIngredients,
    private val ingredientCatalog: Deferred<IngredientCatalog>,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var catalog: IngredientCatalog = IngredientCatalog.EMPTY
    private var allShortcuts: List<Ingredient> = emptyList()

    // L'état est modifié directement, sans combine : le champ de texte doit suivre la frappe sans retard.
    private val _uiState = MutableStateFlow(
        HomeUiState(
            input = savedStateHandle[KEY_INPUT] ?: "",
            ingredients = selectedIngredients.items.value
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            catalog = ingredientCatalog.await()
            allShortcuts = IngredientShortcuts.availableIn(catalog)
            _uiState.update {
                it.copy(
                    catalogStatus = if (catalog.isEmpty()) CatalogStatus.FAILED else CatalogStatus.READY,
                    suggestions = catalog.suggest(it.input),
                    shortcuts = allShortcuts - it.ingredients.toSet()
                )
            }
        }
        viewModelScope.launch {
            selectedIngredients.items.collect { items ->
                _uiState.update { it.copy(ingredients = items, shortcuts = allShortcuts - items.toSet()) }
            }
        }
    }

    fun onInputChange(text: String) {
        savedStateHandle[KEY_INPUT] = text
        _uiState.update { it.copy(input = text, suggestions = catalog.suggest(text), feedback = null) }
    }

    /** Bouton « Add » ou touche du clavier. */
    fun onAddInput() {
        if (!_uiState.value.canAdd) return
        val input = _uiState.value.input.trim()
        when (val result = selectedIngredients.add(input, catalog)) {
            AddIngredientResult.InvalidFormat -> showFeedback(InputFeedback.InvalidFormat)
            AddIngredientResult.Unknown -> showFeedback(InputFeedback.Unknown(input))
            else -> onResult(result, catalog.find(input)?.ingredient?.name ?: input)
        }
    }

    /** Suggestion ou raccourci touché : l'ingrédient est déjà reconnu. */
    fun onAddIngredient(ingredient: Ingredient) {
        onResult(selectedIngredients.add(ingredient), ingredient.name)
    }

    fun onRemoveIngredient(ingredient: Ingredient) {
        selectedIngredients.remove(ingredient)
        _uiState.update { it.copy(feedback = null) }
    }

    private fun onResult(result: AddIngredientResult, name: String) {
        when (result) {
            is AddIngredientResult.Added -> onInputChange("")
            AddIngredientResult.Duplicate -> showFeedback(InputFeedback.Duplicate(name))
            // Saisie vide ignorée ; la limite est affichée en permanence par isListFull.
            else -> Unit
        }
    }

    private fun showFeedback(feedback: InputFeedback) {
        _uiState.update { it.copy(feedback = feedback, suggestions = emptyList()) }
    }

    private companion object {
        const val KEY_INPUT = "home_input"
    }
}
