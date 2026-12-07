package com.example.mealmatch.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mealmatch.R
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.ui.components.MealMatchTopBar
import com.example.mealmatch.ui.components.RemovableChip
import com.example.mealmatch.ui.theme.Spacing

private const val CHIP_ANIMATION_MILLIS = 200
private const val COLLAPSED_SHORTCUTS = 8

/** Relie l'écran d'accueil à son ViewModel : lit l'état et transmet les actions. */
@Composable
fun HomeRoute(viewModel: HomeViewModel, onFindRecipes: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onInputChange = viewModel::onInputChange,
        onAddInput = viewModel::onAddInput,
        onAddIngredient = viewModel::onAddIngredient,
        onRemoveIngredient = viewModel::onRemoveIngredient,
        onFindRecipes = onFindRecipes
    )
}

/** Écran d'accueil piloté uniquement par son état. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onInputChange: (String) -> Unit,
    onAddInput: () -> Unit,
    onAddIngredient: (Ingredient) -> Unit,
    onRemoveIngredient: (Ingredient) -> Unit,
    onFindRecipes: () -> Unit
) {
    Scaffold(
        topBar = { MealMatchTopBar(title = stringResource(R.string.app_name)) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                // Clavier ouvert : l'accroche et les raccourcis laissent la place à la saisie.
                // Le focus est vérifié aussi : au démarrage, Android 7 annonce parfois un clavier absent.
                var isInputFocused by remember { mutableStateOf(false) }
                val isTyping = isInputFocused && WindowInsets.isImeVisible
                if (!isTyping) Headline()
                if (uiState.status == HomeStatus.LOADING) LinearProgressIndicator(Modifier.fillMaxWidth())
                IngredientInput(
                    uiState = uiState,
                    onInputChange = onInputChange,
                    onAddInput = onAddInput,
                    onAddIngredient = onAddIngredient,
                    onFocusChange = { isInputFocused = it }
                )
                if (!isTyping && uiState.canAdd && uiState.shortcuts.isNotEmpty()) {
                    QuickAdd(uiState.shortcuts, onAddIngredient)
                }
                IngredientList(uiState.ingredients, onRemoveIngredient)
                Text(
                    text = stringResource(R.string.home_staples_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SearchButton(canSearch = uiState.canSearch, onClick = onFindRecipes)
        }
    }
}

/** Accroche affichée en haut de l'accueil. */
@Composable
private fun Headline() {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Zone de saisie : champ, bouton « Add », message d'aide ou d'erreur et suggestions du catalogue. */
@Composable
private fun IngredientInput(
    uiState: HomeUiState,
    onInputChange: (String) -> Unit,
    onAddInput: () -> Unit,
    onAddIngredient: (Ingredient) -> Unit,
    onFocusChange: (Boolean) -> Unit
) {
    // Un doublon ou une liste pleine n'est pas une erreur : texte neutre, sans rouge.
    val isError = uiState.status == HomeStatus.ERROR ||
        uiState.feedback is InputFeedback.Unknown ||
        uiState.feedback is InputFeedback.InvalidFormat

    Column {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.Top
        ) {
            OutlinedTextField(
                value = uiState.input,
                onValueChange = onInputChange,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { onFocusChange(it.isFocused) },
                enabled = !uiState.isListFull && uiState.status != HomeStatus.ERROR,
                label = { Text(stringResource(R.string.input_label)) },
                supportingText = {
                    Text(
                        text = supportingText(uiState),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                },
                trailingIcon = if (isError) {
                    { Icon(painterResource(R.drawable.ic_error), contentDescription = null) }
                } else {
                    null
                },
                isError = isError,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onAddInput() })
            )
            FilledTonalButton(
                onClick = onAddInput,
                enabled = uiState.canAdd && uiState.input.isNotBlank(),
                modifier = Modifier
                    .padding(top = Spacing.md)
                    .heightIn(min = Spacing.minTouchTarget)
            ) {
                Text(stringResource(R.string.action_add))
            }
        }
        if (uiState.canAdd) {
            uiState.suggestions.forEach { suggestion ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onAddIngredient(suggestion) }
                        .heightIn(min = Spacing.minTouchTarget)
                        .padding(horizontal = Spacing.lg),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(suggestion.name, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/** Texte sous le champ : erreur de catalogue, liste pleine, refus de saisie ou aide par défaut. */
@Composable
private fun supportingText(uiState: HomeUiState): String {
    val max = SelectedIngredients.MAX_INGREDIENTS
    return when {
        uiState.status == HomeStatus.ERROR -> stringResource(R.string.catalog_error)
        uiState.isListFull -> stringResource(R.string.input_error_limit, max)
        else -> when (val feedback = uiState.feedback) {
            is InputFeedback.Unknown -> stringResource(R.string.input_error_unknown, feedback.input)
            is InputFeedback.Duplicate -> stringResource(R.string.input_error_duplicate, feedback.name)
            InputFeedback.InvalidFormat -> stringResource(R.string.input_error_format)
            null -> stringResource(R.string.input_help, max)
        }
    }
}

/** Raccourcis : les premiers seulement, puis toute la liste à la demande. */
@Composable
private fun QuickAdd(shortcuts: List<Ingredient>, onAddIngredient: (Ingredient) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val visible = if (expanded) shortcuts else shortcuts.take(COLLAPSED_SHORTCUTS)
    Column {
        SectionTitle(stringResource(R.string.home_quick_add))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            visible.forEach { ingredient ->
                SuggestionChip(
                    onClick = { onAddIngredient(ingredient) },
                    label = { Text(ingredient.name) }
                )
            }
            if (shortcuts.size > COLLAPSED_SHORTCUTS) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(
                        stringResource(
                            if (expanded) R.string.home_quick_add_less else R.string.home_quick_add_more
                        )
                    )
                }
            }
        }
    }
}

/** Ingrédients déjà choisis, sous forme de puces qu'un toucher retire. */
@Composable
private fun IngredientList(ingredients: List<Ingredient>, onRemove: (Ingredient) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle(stringResource(R.string.home_your_ingredients))
            Text(
                text = stringResource(
                    R.string.home_ingredient_count,
                    ingredients.size,
                    SelectedIngredients.MAX_INGREDIENTS
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (ingredients.isEmpty()) {
            Text(
                text = stringResource(R.string.home_list_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                ingredients.forEach { ingredient ->
                    key(ingredient.key) {
                        // Animation d'apparition de la puce ajoutée.
                        val visibility = remember { MutableTransitionState(false) }
                        visibility.targetState = true
                        AnimatedVisibility(
                            visibleState = visibility,
                            enter = fadeIn(tween(CHIP_ANIMATION_MILLIS)) +
                                scaleIn(tween(CHIP_ANIMATION_MILLIS), initialScale = 0.8f)
                        ) {
                            RemovableChip(
                                label = ingredient.name,
                                removeDescription = stringResource(
                                    R.string.remove_ingredient_description,
                                    ingredient.name
                                ),
                                onRemove = { onRemove(ingredient) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Titre de section, annoncé comme titre aux lecteurs d'écran. */
@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() }
    )
}

/** Action principale, toujours visible en bas ; grisée avec un texte d'aide tant qu'aucun ingrédient n'est saisi. */
@Composable
private fun SearchButton(canSearch: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        if (!canSearch) {
            Text(
                text = stringResource(R.string.home_empty_help),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = onClick,
            enabled = canSearch,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.minTouchTarget)
        ) {
            Text(stringResource(R.string.home_find_recipes))
        }
    }
}
