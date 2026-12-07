package com.example.mealmatch.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mealmatch.R
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.ui.components.MealMatchTopBar
import com.example.mealmatch.ui.components.RecipeCard
import com.example.mealmatch.ui.components.RemoveFavoriteDialog
import com.example.mealmatch.ui.components.StateAction
import com.example.mealmatch.ui.components.StateMessage
import com.example.mealmatch.ui.components.UserMessage
import com.example.mealmatch.ui.components.UserMessageEffect
import com.example.mealmatch.ui.theme.Spacing

/** Relie l'écran Favoris à son ViewModel : lit l'état et transmet les actions. */
@Composable
fun FavoritesRoute(
    viewModel: FavoritesViewModel,
    onOpenMeal: (String) -> Unit,
    onFindRecipes: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    FavoritesScreen(
        uiState = uiState,
        message = message,
        onOpenMeal = onOpenMeal,
        onFindRecipes = onFindRecipes,
        onRemoveClick = viewModel::onRemoveClick,
        onConfirmRemoval = viewModel::onConfirmRemoval,
        onDismissRemoval = viewModel::onDismissRemoval,
        onMessageShown = viewModel::onMessageShown
    )
}

/** Écran Favoris piloté uniquement par son état. */
@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    message: UserMessage?,
    onOpenMeal: (String) -> Unit,
    onFindRecipes: () -> Unit,
    onRemoveClick: (FavoriteMeal) -> Unit,
    onConfirmRemoval: () -> Unit,
    onDismissRemoval: () -> Unit,
    onMessageShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    UserMessageEffect(message, snackbarHostState, onShown = onMessageShown)

    Scaffold(
        topBar = { MealMatchTopBar(title = stringResource(R.string.tab_favorites)) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            FavoritesUiState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            FavoritesUiState.Empty -> StateMessage(
                iconRes = R.drawable.ic_favorite_border,
                text = stringResource(R.string.favorites_empty),
                modifier = modifier,
                primaryAction = StateAction(stringResource(R.string.home_find_recipes), onFindRecipes)
            )
            is FavoritesUiState.Success -> {
                FavoritesList(uiState.favorites, onOpenMeal, onRemoveClick, modifier)
                uiState.pendingRemoval?.let {
                    RemoveFavoriteDialog(it.meal.name, onConfirmRemoval, onDismissRemoval)
                }
            }
        }
    }
}

/** Liste paresseuse (LazyColumn) des favoris ; seules les cartes visibles sont composées. */
@Composable
private fun FavoritesList(
    favorites: List<FavoriteMeal>,
    onOpenMeal: (String) -> Unit,
    onRemoveClick: (FavoriteMeal) -> Unit,
    modifier: Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item(key = "count") {
            Text(
                text = pluralStringResource(R.plurals.favorites_count, favorites.size, favorites.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items = favorites, key = { it.meal.id }) { favorite ->
            RecipeCard(
                meal = favorite.meal,
                isFavorite = true,
                onClick = { onOpenMeal(favorite.meal.id) },
                onFavoriteClick = { onRemoveClick(favorite) }
            )
        }
    }
}
