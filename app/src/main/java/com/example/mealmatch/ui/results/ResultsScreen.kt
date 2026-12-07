package com.example.mealmatch.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mealmatch.R
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.ResultsFilter
import com.example.mealmatch.ui.components.InfoCard
import com.example.mealmatch.ui.components.MealMatchTopBar
import com.example.mealmatch.ui.components.RecipeCard
import com.example.mealmatch.ui.components.RecipeCardPlaceholder
import com.example.mealmatch.ui.components.RemovableChip
import com.example.mealmatch.ui.components.StateAction
import com.example.mealmatch.ui.components.StateMessage
import com.example.mealmatch.ui.components.UserMessageEffect
import com.example.mealmatch.ui.theme.Spacing

private const val PLACEHOLDER_CARDS = 4

/** Actions de l'écran, regroupées pour garder des signatures lisibles. */
data class ResultsActions(
    val onBack: () -> Unit,
    val onOpenMeal: (String) -> Unit,
    val onViewFavorites: () -> Unit,
    val onSearchAgain: () -> Unit,
    val onCategoryChange: (String?) -> Unit,
    val onMinScoreChange: (Int?) -> Unit,
    val onResetFilters: () -> Unit,
    val onToggleFavorite: (Meal) -> Unit,
    val onUndoRemoval: (FavoriteMeal) -> Unit,
    val onMessageShown: () -> Unit
)

/** Relie l'écran Résultats à son ViewModel : lit l'état et transmet les actions. */
@Composable
fun ResultsRoute(
    viewModel: ResultsViewModel,
    onBack: () -> Unit,
    onOpenMeal: (String) -> Unit,
    onViewFavorites: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ResultsScreen(
        uiState = uiState,
        actions = ResultsActions(
            onBack = onBack,
            onOpenMeal = onOpenMeal,
            onViewFavorites = onViewFavorites,
            onSearchAgain = viewModel::onSearchAgain,
            onCategoryChange = viewModel::onCategoryChange,
            onMinScoreChange = viewModel::onMinScoreChange,
            onResetFilters = viewModel::onResetFilters,
            onToggleFavorite = viewModel::onToggleFavorite,
            onUndoRemoval = viewModel::onUndoRemoval,
            onMessageShown = viewModel::onMessageShown
        )
    )
}

/** Écran Résultats piloté uniquement par son état : un contenu par état. */
@Composable
fun ResultsScreen(uiState: ResultsUiState, actions: ResultsActions) {
    val snackbarHostState = remember { SnackbarHostState() }
    UserMessageEffect(
        message = (uiState as? ResultsUiState.Success)?.message,
        snackbarHostState = snackbarHostState,
        onShown = actions.onMessageShown,
        onUndo = actions.onUndoRemoval
    )

    Scaffold(
        topBar = { MealMatchTopBar(title = stringResource(R.string.results_title), onBack = actions.onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            is ResultsUiState.Loading -> LoadingContent(uiState, onCancel = actions.onBack, modifier = modifier)
            is ResultsUiState.Success -> SuccessContent(uiState, actions, modifier)
            is ResultsUiState.Empty -> EmptyContent(uiState.reason, actions, modifier)
            ResultsUiState.Error -> StateMessage(
                iconRes = R.drawable.ic_error,
                text = stringResource(R.string.results_error_service),
                modifier = modifier,
                primaryAction = StateAction(stringResource(R.string.action_try_again), actions.onSearchAgain),
                secondaryAction = StateAction(stringResource(R.string.action_edit_ingredients), actions.onBack)
            )
        }
    }
}

/** Recherche en cours : cartes grisées, puis un bouton « Cancel » si l'attente est longue. */
@Composable
private fun LoadingContent(state: ResultsUiState.Loading, onCancel: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Text(
            text = pluralStringResource(R.plurals.results_loading, state.ingredientCount, state.ingredientCount),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        if (state.isLong) {
            InfoCard(
                text = stringResource(R.string.results_loading_long),
                action = StateAction(stringResource(R.string.action_cancel), onCancel)
            )
        }
        repeat(PLACEHOLDER_CARDS) { RecipeCardPlaceholder() }
    }
}

/** Aucun résultat : message et actions adaptés à la raison. */
@Composable
private fun EmptyContent(reason: EmptyReason, actions: ResultsActions, modifier: Modifier) {
    val edit = StateAction(stringResource(R.string.action_edit_ingredients), actions.onBack)
    when (reason) {
        EmptyReason.NO_INGREDIENTS -> StateMessage(
            iconRes = R.drawable.ic_search,
            text = stringResource(R.string.home_empty_help),
            modifier = modifier,
            primaryAction = edit
        )
        EmptyReason.NO_MATCH -> StateMessage(
            iconRes = R.drawable.ic_search,
            text = stringResource(R.string.results_empty),
            modifier = modifier,
            primaryAction = edit
        )
        EmptyReason.NO_MATCH_WITH_FILTERS -> StateMessage(
            iconRes = R.drawable.ic_search,
            text = stringResource(R.string.results_empty_filters),
            modifier = modifier,
            primaryAction = StateAction(stringResource(R.string.action_reset_filters), actions.onResetFilters)
        )
        EmptyReason.NO_MATCH_OFFLINE -> StateMessage(
            iconRes = R.drawable.ic_cloud_off,
            text = stringResource(R.string.results_error_no_connection),
            modifier = modifier,
            primaryAction = StateAction(stringResource(R.string.action_try_again), actions.onSearchAgain),
            secondaryAction = StateAction(stringResource(R.string.action_view_favorites), actions.onViewFavorites)
        )
    }
}

/** Liste paresseuse (LazyColumn) des recettes triées par score. */
@Composable
private fun SuccessContent(state: ResultsUiState.Success, actions: ResultsActions, modifier: Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item(key = "header") { Header(state, actions) }
        items(items = state.matches, key = { it.meal.id }) { match ->
            RecipeCard(
                meal = match.meal,
                isFavorite = match.meal.id in state.favoriteIds,
                onClick = { actions.onOpenMeal(match.meal.id) },
                onFavoriteClick = { actions.onToggleFavorite(match.meal) },
                score = match.score
            )
        }
    }
}

/** En-tête de la liste : ingrédients cherchés, bannières d'information, nombre de résultats et filtres. */
@Composable
private fun Header(state: ResultsUiState.Success, actions: ResultsActions) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.results_based_on, state.searched.joinToString { it.name }),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = actions.onBack) { Text(stringResource(R.string.action_edit)) }
        }
        if (state.isListChanged) {
            InfoCard(
                text = stringResource(R.string.results_list_changed),
                action = StateAction(stringResource(R.string.action_update_results), actions.onSearchAgain)
            )
        }
        if (state.isOffline) {
            InfoCard(
                text = stringResource(R.string.results_offline),
                action = StateAction(stringResource(R.string.action_try_again), actions.onSearchAgain)
            )
        }
        if (state.isPartial) InfoCard(text = stringResource(R.string.results_partial))
        Text(
            text = pluralStringResource(R.plurals.results_count, state.matches.size, state.matches.size),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Filters(state, actions)
    }
}

/** Filtres par catégorie et score minimum ; les filtres actifs apparaissent en puces. */
@Composable
private fun Filters(state: ResultsUiState.Success, actions: ResultsActions) {
    val any = stringResource(R.string.filter_any)
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            FilterMenu(
                label = stringResource(R.string.filter_category),
                isActive = state.filter.category != null,
                options = listOf<String?>(null) + state.categories,
                optionLabel = { it ?: any },
                onSelect = actions.onCategoryChange
            )
            FilterMenu(
                label = stringResource(R.string.filter_min_match),
                isActive = state.filter.minScore != null,
                options = listOf<Int?>(null) + ResultsFilter.MIN_SCORE_OPTIONS,
                optionLabel = { if (it == null) any else stringResource(R.string.filter_percent, it) },
                onSelect = actions.onMinScoreChange
            )
        }
        if (state.filter.isActive) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.filter.category?.let { category ->
                    ActiveFilter(category) { actions.onCategoryChange(null) }
                }
                state.filter.minScore?.let { minScore ->
                    ActiveFilter(stringResource(R.string.filter_min_percent, minScore)) {
                        actions.onMinScoreChange(null)
                    }
                }
            }
        }
    }
}

/** Filtre actif, retiré d'un toucher. */
@Composable
private fun ActiveFilter(label: String, onRemove: () -> Unit) {
    RemovableChip(
        label = label,
        removeDescription = stringResource(R.string.filter_remove_description, label),
        onRemove = onRemove
    )
}

/** Puce qui ouvre un menu. L'ouverture du menu est gardée avec rememberSaveable (rotation). */
@Composable
private fun <T> FilterMenu(
    label: String,
    isActive: Boolean,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = isActive,
            onClick = { expanded = true },
            label = { Text(label) },
            trailingIcon = { Icon(painterResource(R.drawable.ic_arrow_drop_down), contentDescription = null) }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Spacing.minTouchTarget)
                )
            }
        }
    }
}
