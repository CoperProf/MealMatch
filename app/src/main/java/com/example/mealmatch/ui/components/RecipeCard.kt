package com.example.mealmatch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mealmatch.domain.model.MatchScore
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.ui.theme.Spacing

private val ThumbnailSize = 88.dp

/** « Dessert · British » ; une information absente est simplement omise. */
fun Meal.categoryAndOrigin(): String = listOfNotNull(category, origin).joinToString(" · ")

/**
 * Carte de recette, commune à Résultats (avec score) et à Favoris (sans score).
 * Toute la carte ouvre le Détail ; le cœur a sa propre zone de 48 dp.
 */
@Composable
fun RecipeCard(
    meal: Meal,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
    score: MatchScore? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Row(modifier = Modifier.padding(start = Spacing.md, top = Spacing.md, bottom = Spacing.md)) {
            MealImage(
                url = meal.thumbnailUrl,
                size = MealImageSize.THUMBNAIL,
                modifier = Modifier
                    .size(ThumbnailSize)
                    .clip(MaterialTheme.shapes.medium)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val details = meal.categoryAndOrigin()
                if (details.isNotEmpty()) {
                    Text(
                        text = details,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (score != null) CompactScoreIndicator(score)
            }
            FavoriteButton(isFavorite = isFavorite, onClick = onFavoriteClick)
        }
    }
}

/** Carte grisée de même forme, affichée pendant la recherche pour annoncer la liste à venir. */
@Composable
fun RecipeCardPlaceholder(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.outlineVariant
    Card(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(Spacing.md)) {
            Box(
                Modifier
                    .size(ThumbnailSize)
                    .clip(MaterialTheme.shapes.medium)
                    .background(color)
            )
            Column(
                modifier = Modifier.padding(start = Spacing.md, top = Spacing.xs),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                listOf(0.9f, 0.5f, 0.7f).forEach { fraction ->
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .height(14.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(color)
                    )
                }
            }
        }
    }
}
