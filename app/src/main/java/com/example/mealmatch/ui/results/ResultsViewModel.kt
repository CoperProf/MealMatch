package com.example.mealmatch.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmatch.R
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.ResultsFilter
import com.example.mealmatch.domain.repository.FavoritesRepository
import com.example.mealmatch.domain.usecase.FindMealsUseCase
import com.example.mealmatch.domain.usecase.MealSearchResult
import com.example.mealmatch.ui.components.UserMessage
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel des Résultats : la recherche vit ici. Elle est lancée une seule fois, conservée quand on ouvre
 * un Détail, et annulée quand l'écran quitte la pile.
 */
class ResultsViewModel(
    private val findMeals: FindMealsUseCase,
    private val favoritesRepository: FavoritesRepository,
    private val selectedIngredients: SelectedIngredients,
    private val ingredientCatalog: Deferred<IngredientCatalog>
) : ViewModel() {

    /** Avancement de la recherche, avant l'application des filtres. */
    private sealed interface SearchState {
        /** Liste d'ingrédients vide : rien à chercher. */
        data object NoIngredients : SearchState

        /** Recherche en cours ; isLong passe à vrai après une longue attente. */
        data class Running(val ingredientCount: Int, val isLong: Boolean = false) : SearchState

        /** Recherche terminée, avec la liste utilisée pour la lancer. */
        data class Done(val searched: List<Ingredient>, val result: MealSearchResult) : SearchState

        /** Recherche impossible (erreur du service ou inconnue). */
        data object Failed : SearchState
    }

    private val search = MutableStateFlow<SearchState>(SearchState.NoIngredients)
    private val filter = MutableStateFlow(ResultsFilter())
    private val message = MutableStateFlow<UserMessage?>(null)
    private var searchJob: Job? = null

    init {
        startSearch()
    }

    val uiState: StateFlow<ResultsUiState> = combine(
        search,
        filter,
        favoritesRepository.observeFavoriteIds(),
        selectedIngredients.items,
        message
    ) { search, filter, favoriteIds, currentList, message ->
        when (search) {
            SearchState.NoIngredients -> ResultsUiState.Empty(EmptyReason.NO_INGREDIENTS)
            is SearchState.Running -> ResultsUiState.Loading(search.ingredientCount, search.isLong)
            SearchState.Failed -> ResultsUiState.Error
            is SearchState.Done -> doneState(search, filter, favoriteIds, currentList, message)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ResultsUiState.Loading(selectedIngredients.items.value.size)
    )

    /** Construit l'état affiché à partir des résultats, des filtres et des favoris. */
    private fun doneState(
        search: SearchState.Done,
        filter: ResultsFilter,
        favoriteIds: Set<String>,
        currentList: List<Ingredient>,
        message: UserMessage?
    ): ResultsUiState {
        val all = search.result.matches
        val visible = filter.apply(all)
        return when {
            all.isEmpty() && search.result.offline -> ResultsUiState.Empty(EmptyReason.NO_MATCH_OFFLINE)
            all.isEmpty() -> ResultsUiState.Empty(EmptyReason.NO_MATCH)
            visible.isEmpty() -> ResultsUiState.Empty(EmptyReason.NO_MATCH_WITH_FILTERS)
            else -> ResultsUiState.Success(
                searched = search.searched,
                matches = visible,
                categories = ResultsFilter.categoriesOf(all),
                filter = filter,
                isPartial = search.result.partial,
                isOffline = search.result.offline,
                isListChanged = currentList.toSet() != search.searched.toSet(),
                favoriteIds = favoriteIds,
                message = message
            )
        }
    }

    /** « Try again » et « Update results » : nouvelle recherche avec la liste actuelle. */
    fun onSearchAgain() {
        message.value = null
        filter.value = ResultsFilter()
        startSearch()
    }

    /** Lance la recherche avec la liste actuelle ; signale une attente longue après LONG_SEARCH_MILLIS. */
    private fun startSearch() {
        searchJob?.cancel()
        val searched = selectedIngredients.items.value
        if (searched.isEmpty()) {
            search.value = SearchState.NoIngredients
            return
        }
        search.value = SearchState.Running(searched.size)
        searchJob = viewModelScope.launch {
            val longWait = launch {
                delay(LONG_SEARCH_MILLIS)
                search.value = SearchState.Running(searched.size, isLong = true)
            }
            val result = findMeals(searched, ingredientCatalog.await())
            longWait.cancel()
            search.value = when (result) {
                is DataResult.Success -> SearchState.Done(searched, result.value)
                is DataResult.Failure -> SearchState.Failed
            }
        }
    }

    // Filtres : appliqués sur les résultats en mémoire, sans nouvel appel réseau.

    /** Filtre par catégorie ; null retire le filtre. */
    fun onCategoryChange(category: String?) = changeFilter { it.copy(category = category) }

    /** Filtre par score minimum ; null retire le filtre. */
    fun onMinScoreChange(minScore: Int?) = changeFilter { it.copy(minScore = minScore) }

    /** Retire tous les filtres. */
    fun onResetFilters() = changeFilter { ResultsFilter() }

    /** Applique un changement de filtre et ferme le message en cours. */
    private fun changeFilter(transform: (ResultsFilter) -> ResultsFilter) {
        message.value = null
        filter.update(transform)
    }

    /** Cœur d'une carte : ajout ou retrait immédiat, avec « Undo » après un retrait. */
    fun onToggleFavorite(meal: Meal) {
        viewModelScope.launch {
            val isFavorite = meal.id in favoritesRepository.observeFavoriteIds().first()
            message.value = if (isFavorite) remove(meal) else add(meal, System.currentTimeMillis())
        }
    }

    /** « Undo » : remet le favori avec sa date d'origine, donc à la même place dans la liste. */
    fun onUndoRemoval(favorite: FavoriteMeal) {
        viewModelScope.launch { message.value = add(favorite.meal, favorite.savedAt) }
    }

    /** Appelé par l'écran une fois le message affiché. */
    fun onMessageShown() {
        message.value = null
    }

    private suspend fun add(meal: Meal, savedAt: Long) = UserMessage(
        if (favoritesRepository.add(meal, savedAt)) R.string.favorite_added else R.string.favorite_save_failed
    )

    private suspend fun remove(meal: Meal): UserMessage {
        val favorite = favoritesRepository.getFavorite(meal.id)
        return if (favoritesRepository.remove(meal.id)) {
            UserMessage(R.string.favorite_removed, undo = favorite)
        } else {
            UserMessage(R.string.favorite_remove_failed)
        }
    }

    companion object {
        const val LONG_SEARCH_MILLIS = 10_000L
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
