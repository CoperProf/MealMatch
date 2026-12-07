package com.example.mealmatch.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmatch.R
import com.example.mealmatch.domain.ScoreCalculator
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.repository.FavoritesRepository
import com.example.mealmatch.domain.repository.MealRepository
import com.example.mealmatch.ui.components.UserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel du Détail : reçoit seulement l'identifiant de la recette, la charge (cache, favoris ou
 * TheMealDB), calcule son score avec la liste actuelle et gère le cœur.
 */
class DetailViewModel(
    private val mealId: String,
    private val mealRepository: MealRepository,
    private val favoritesRepository: FavoritesRepository,
    selectedIngredients: SelectedIngredients
) : ViewModel() {

    /** Avancement du chargement de la recette, avant le calcul du score. */
    private sealed interface LoadState {
        /** Chargement en cours. */
        data object Loading : LoadState

        /** Recette obtenue ; le score est calculé à part. */
        data class Loaded(val meal: Meal) : LoadState

        /** Recette introuvable ou erreur. */
        data class Failed(val error: DetailError) : LoadState
    }

    private val load = MutableStateFlow<LoadState>(LoadState.Loading)
    private val isConfirmingRemoval = MutableStateFlow(false)
    private val message = MutableStateFlow<UserMessage?>(null)

    init {
        loadMeal()
    }

    // Le score est recalculé dès que la liste d'ingrédients change.
    val uiState: StateFlow<DetailUiState> = combine(
        load,
        favoritesRepository.observeFavoriteIds(),
        selectedIngredients.items,
        isConfirmingRemoval,
        message
    ) { load, favoriteIds, ingredients, isConfirmingRemoval, message ->
        when (load) {
            LoadState.Loading -> DetailUiState.Loading
            is LoadState.Failed -> DetailUiState.Error(load.error)
            is LoadState.Loaded -> DetailUiState.Success(
                match = ScoreCalculator.match(load.meal, ingredients),
                hasActiveList = ingredients.isNotEmpty(),
                isFavorite = load.meal.id in favoriteIds,
                isConfirmingRemoval = isConfirmingRemoval,
                message = message
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DetailUiState.Loading
    )

    /** Aussi utilisé par « Try again ». */
    fun loadMeal() {
        load.value = LoadState.Loading
        viewModelScope.launch {
            load.value = when (val result = mealRepository.getMeal(mealId)) {
                is DataResult.Success -> result.value?.let { LoadState.Loaded(it) }
                    ?: LoadState.Failed(DetailError.NOT_FOUND)
                is DataResult.Failure -> LoadState.Failed(
                    if (result.error == DomainError.NO_CONNECTION) DetailError.NO_CONNECTION else DetailError.SERVICE
                )
            }
        }
    }

    /** Cœur vide : ajout immédiat. Cœur plein : demande de confirmation. */
    fun onFavoriteClick() {
        val state = uiState.value as? DetailUiState.Success ?: return
        if (state.isFavorite) {
            isConfirmingRemoval.value = true
        } else {
            viewModelScope.launch {
                val added = favoritesRepository.add(state.match.meal, System.currentTimeMillis())
                message.value = UserMessage(if (added) R.string.favorite_added else R.string.favorite_save_failed)
            }
        }
    }

    /** Retrait confirmé : supprime le favori et affiche un message. */
    fun onConfirmRemoval() {
        isConfirmingRemoval.value = false
        viewModelScope.launch {
            val removed = favoritesRepository.remove(mealId)
            message.value = UserMessage(if (removed) R.string.favorite_removed else R.string.favorite_remove_failed)
        }
    }

    /** Ferme la confirmation sans rien retirer. */
    fun onDismissRemoval() {
        isConfirmingRemoval.value = false
    }

    /** Appelé par l'écran une fois le message affiché, pour ne pas le montrer deux fois. */
    fun onMessageShown() {
        message.value = null
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
