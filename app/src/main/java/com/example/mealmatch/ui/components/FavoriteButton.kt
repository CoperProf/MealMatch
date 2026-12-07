package com.example.mealmatch.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.mealmatch.R

private const val HEART_ANIMATION_MILLIS = 250

/** Cœur vide ou plein, avec un petit rebond quand l'état change. L'état est annoncé aux lecteurs d'écran. */
@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    var animatedState by remember { mutableStateOf(isFavorite) }
    LaunchedEffect(isFavorite) {
        // Pas d'animation au premier affichage, seulement après une bascule.
        if (animatedState != isFavorite) {
            animatedState = isFavorite
            scale.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = HEART_ANIMATION_MILLIS
                    0.7f at 0
                    1.25f at HEART_ANIMATION_MILLIS / 2
                }
            )
        }
    }

    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(
                if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            ),
            contentDescription = stringResource(
                if (isFavorite) R.string.favorite_remove_description else R.string.favorite_add_description
            ),
            tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        )
    }
}
