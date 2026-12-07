package com.example.mealmatch.ui.detail

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mealmatch.R
import com.example.mealmatch.domain.model.IngredientStatus
import com.example.mealmatch.domain.model.MatchScore
import com.example.mealmatch.domain.model.MatchedIngredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient
import com.example.mealmatch.ui.components.FavoriteButton
import com.example.mealmatch.ui.components.InfoCard
import com.example.mealmatch.ui.components.LargeScoreIndicator
import com.example.mealmatch.ui.components.MealImage
import com.example.mealmatch.ui.components.MealImageSize
import com.example.mealmatch.ui.components.MealMatchTopBar
import com.example.mealmatch.ui.components.RemoveFavoriteDialog
import com.example.mealmatch.ui.components.ScoreHelpDialog
import com.example.mealmatch.ui.components.StateAction
import com.example.mealmatch.ui.components.StateMessage
import com.example.mealmatch.ui.components.UserMessageEffect
import com.example.mealmatch.ui.theme.InstructionsTextStyle
import com.example.mealmatch.ui.theme.MealMatchTheme
import com.example.mealmatch.ui.theme.Spacing

/** Relie l'écran Détail à son ViewModel : lit l'état et transmet les actions. */
@Composable
fun DetailRoute(viewModel: DetailViewModel, onBack: () -> Unit, onGoHome: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    KeepScreenOn()
    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onGoHome = onGoHome,
        onRetry = viewModel::loadMeal,
        onFavoriteClick = viewModel::onFavoriteClick,
        onConfirmRemoval = viewModel::onConfirmRemoval,
        onDismissRemoval = viewModel::onDismissRemoval,
        onMessageShown = viewModel::onMessageShown
    )
}

/** Garde l'écran allumé tant que la recette est affichée, pour cuisiner sans toucher le téléphone. */
@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

/** Écran Détail sans ViewModel, piloté uniquement par son état (testable et prévisualisable). */
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onRetry: () -> Unit,
    onFavoriteClick: () -> Unit,
    onConfirmRemoval: () -> Unit,
    onDismissRemoval: () -> Unit,
    onMessageShown: () -> Unit
) {
    val success = uiState as? DetailUiState.Success
    val snackbarHostState = remember { SnackbarHostState() }
    UserMessageEffect(success?.message, snackbarHostState, onShown = onMessageShown)

    Scaffold(
        topBar = {
            MealMatchTopBar(title = stringResource(R.string.detail_title), onBack = onBack) {
                if (success != null) FavoriteButton(success.isFavorite, onFavoriteClick)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            DetailUiState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is DetailUiState.Success -> RecipeContent(uiState, onGoHome, modifier)
            is DetailUiState.Error -> StateMessage(
                iconRes = if (uiState.error == DetailError.NO_CONNECTION) R.drawable.ic_cloud_off else R.drawable.ic_error,
                text = stringResource(
                    if (uiState.error == DetailError.NO_CONNECTION) {
                        R.string.results_error_no_connection
                    } else {
                        R.string.detail_error
                    }
                ),
                modifier = modifier,
                primaryAction = StateAction(stringResource(R.string.action_try_again), onRetry),
                secondaryAction = StateAction(stringResource(R.string.action_back), onBack)
            )
        }
    }

    if (success?.isConfirmingRemoval == true) {
        RemoveFavoriteDialog(success.match.meal.name, onConfirmRemoval, onDismissRemoval)
    }
}

/** Contenu de la recette : image, titre, score, ingrédients, puis instructions et notes. */
@Composable
private fun RecipeContent(state: DetailUiState.Success, onGoHome: () -> Unit, modifier: Modifier) {
    val meal = state.match.meal
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        MealImage(
            url = meal.thumbnailUrl,
            size = MealImageSize.LARGE,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                // En paysage, l'image ne doit pas remplir tout l'écran.
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(MaterialTheme.shapes.medium)
        )
        Title(meal)
        ScoreSection(state, onGoHome)
        IngredientsSection(state)
        InstructionsSection(meal.instructions)
        Notes()
    }
}

/** Nom de la recette, suivi de sa catégorie et de son origine. */
@Composable
private fun Title(meal: Meal) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            text = meal.name,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            listOfNotNull(meal.category, meal.origin).forEach { Label(it) }
        }
    }
}

/** Étiquette de catégorie ou d'origine, non interactive : elle n'a donc pas l'apparence d'un bouton. */
@Composable
private fun Label(text: String) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
        )
    }
}

/** Zone du score, en trois variantes : score, invitation à saisir des ingrédients, score indisponible. */
@Composable
private fun ScoreSection(state: DetailUiState.Success, onGoHome: () -> Unit) {
    val score = state.match.score
    when {
        score == null -> InfoCard(text = stringResource(R.string.score_unavailable))
        !state.hasActiveList -> InfoCard(
            text = stringResource(R.string.score_no_list),
            action = StateAction(stringResource(R.string.action_go_home), onGoHome)
        )
        else -> ScoreCard(score)
    }
}

/** Carte du score ; la toucher ouvre l'aide. L'ouverture de l'aide est gardée avec rememberSaveable (rotation). */
@Composable
private fun ScoreCard(score: MatchScore) {
    var isHelpOpen by rememberSaveable { mutableStateOf(false) }
    Card(
        onClick = { isHelpOpen = true },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Column(modifier = Modifier.padding(start = Spacing.lg, top = Spacing.lg, end = Spacing.lg)) {
            LargeScoreIndicator(score)
            TextButton(onClick = { isHelpOpen = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = Spacing.sm)
                        .size(18.dp)
                )
                Text(stringResource(R.string.score_help_title))
            }
        }
    }
    if (isHelpOpen) ScoreHelpDialog(onDismiss = { isHelpOpen = false })
}

/** Section des ingrédients : groupés par statut s'il y a une liste active, sinon dans l'ordre de la recette. */
@Composable
private fun IngredientsSection(state: DetailUiState.Success) {
    val lines = state.match.lines
    if (lines.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        SectionTitle(R.string.detail_ingredients)
        if (state.hasActiveList) {
            val success = MealMatchTheme.success.success
            val colors = MaterialTheme.colorScheme
            IngredientGroup(
                lines, IngredientStatus.OWNED, R.string.detail_group_owned,
                R.drawable.ic_check_circle, success
            )
            IngredientGroup(
                lines, IngredientStatus.ASSUMED, R.string.detail_group_assumed,
                R.drawable.ic_check_circle_outline, colors.secondary
            )
            IngredientGroup(
                lines, IngredientStatus.MISSING, R.string.detail_group_missing,
                R.drawable.ic_remove, colors.onSurfaceVariant
            )
        } else {
            lines.forEach { IngredientLine(it.line) }
        }
    }
}

/** Un groupe d'ingrédients (« You have » ou « Missing ») ; un groupe vide n'apparaît pas. Le titre dit le statut, pas seulement la couleur. */
@Composable
private fun IngredientGroup(
    lines: List<MatchedIngredient>,
    status: IngredientStatus,
    @StringRes titleRes: Int,
    @DrawableRes iconRes: Int,
    iconColor: Color
) {
    val group = lines.filter { it.status == status }
    if (group.isEmpty()) return
    Text(
        text = stringResource(titleRes, group.size),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .padding(top = Spacing.xs)
            .semantics { heading() }
    )
    group.forEach { matched ->
        IngredientLine(matched.line) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Une ligne d'ingrédient : icône de statut, nom et quantité. */
@Composable
private fun IngredientLine(line: MealIngredient, icon: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Text(
            text = line.ingredient.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = line.measure,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

/** Instructions de préparation, affichées telles que fournies par TheMealDB. */
@Composable
private fun InstructionsSection(instructions: String) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        SectionTitle(R.string.detail_instructions)
        Text(
            text = instructions.ifBlank { stringResource(R.string.detail_no_instructions) },
            style = InstructionsTextStyle
        )
    }
}

/** Rappel sur les allergènes et mention de la source des données. */
@Composable
private fun Notes() {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Icon(
                painter = painterResource(R.drawable.ic_info),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.detail_allergy_note),
                style = MaterialTheme.typography.bodyMedium,
                color = color
            )
        }
        Text(
            text = stringResource(R.string.detail_credit),
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

/** Titre de section, annoncé comme titre aux lecteurs d'écran. */
@Composable
private fun SectionTitle(@StringRes titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() }
    )
}
