package com.example.mealmatch.ui.components

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import com.example.mealmatch.R
import com.example.mealmatch.domain.model.FavoriteMeal

/**
 * Message court à usage unique (snackbar) : il fait partie de l'état de l'écran, est affiché une fois,
 * puis effacé par le ViewModel quand l'écran signale qu'il l'a montré.
 * Ce n'est pas une data class : deux messages identiques à la suite doivent s'afficher tous les deux.
 */
class UserMessage(
    @param:StringRes val textRes: Int,
    /** Favori à rétablir si l'utilisateur touche « Undo » ; null : pas de bouton. */
    val undo: FavoriteMeal? = null
)

/** Affiche le message dans la snackbar, puis prévient le ViewModel. */
@Composable
fun UserMessageEffect(
    message: UserMessage?,
    snackbarHostState: SnackbarHostState,
    onShown: () -> Unit,
    onUndo: (FavoriteMeal) -> Unit = {}
) {
    if (message == null) return
    val text = stringResource(message.textRes)
    val undoLabel = stringResource(R.string.action_undo)
    val currentOnShown by rememberUpdatedState(onShown)
    val currentOnUndo by rememberUpdatedState(onUndo)

    LaunchedEffect(message) {
        val result = snackbarHostState.showSnackbar(
            message = text,
            actionLabel = undoLabel.takeIf { message.undo != null },
            // Plus long avec « Undo » : il faut le temps de lire, puis de toucher le bouton.
            duration = if (message.undo != null) SnackbarDuration.Long else SnackbarDuration.Short
        )
        currentOnShown()
        if (result == SnackbarResult.ActionPerformed) message.undo?.let(currentOnUndo)
    }
}
