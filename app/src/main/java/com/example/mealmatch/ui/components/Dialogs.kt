package com.example.mealmatch.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mealmatch.R
import com.example.mealmatch.ui.theme.Spacing

/** Confirmation de retrait d'un favori, sur Détail et Favoris (D-081). */
@Composable
fun RemoveFavoriteDialog(mealName: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.favorite_remove_title)) },
        text = { Text(stringResource(R.string.favorite_remove_body, mealName)) },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.heightIn(min = Spacing.minTouchTarget)) {
                Text(stringResource(R.string.action_remove))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = Spacing.minTouchTarget)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

/** Aide « How is the score calculated? » (D-080). */
@Composable
fun ScoreHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.score_help_title)) },
        text = { Text(stringResource(R.string.score_help_body)) },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = Spacing.minTouchTarget)) {
                Text(stringResource(R.string.action_got_it))
            }
        }
    )
}
