package com.example.mealmatch.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.mealmatch.R
import com.example.mealmatch.ui.theme.Spacing

/** Carte d'information avec une icône, un texte et un bouton facultatif : bannières de Résultats, invitation du Détail. */
@Composable
fun InfoCard(
    text: String,
    modifier: Modifier = Modifier,
    action: StateAction? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painter = painterResource(R.drawable.ic_info), contentDescription = null)
                Text(text = text, style = MaterialTheme.typography.bodyMedium)
            }
            action?.let {
                TextButton(onClick = it.onClick, modifier = Modifier.align(Alignment.End)) {
                    Text(it.label, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
    }
}
