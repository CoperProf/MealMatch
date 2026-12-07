package com.example.mealmatch.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mealmatch.ui.theme.Spacing

/** Bouton d'un message d'état : un texte et ce qu'il fait. */
data class StateAction(val label: String, val onClick: () -> Unit)

/** Message centré (icône, titre, texte, actions) pour tous les états vides, d'erreur et hors connexion. */
@Composable
fun StateMessage(
    @DrawableRes iconRes: Int,
    text: String,
    modifier: Modifier = Modifier,
    primaryAction: StateAction? = null,
    secondaryAction: StateAction? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.lg, Alignment.CenterVertically)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
        )
        Text(text = text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        primaryAction?.let {
            Button(onClick = it.onClick, modifier = Modifier.heightIn(min = Spacing.minTouchTarget)) {
                Text(it.label)
            }
        }
        secondaryAction?.let {
            OutlinedButton(onClick = it.onClick, modifier = Modifier.heightIn(min = Spacing.minTouchTarget)) {
                Text(it.label)
            }
        }
    }
}
