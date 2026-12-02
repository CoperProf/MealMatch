package com.example.mealmatch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.mealmatch.R

/** Tailles proposées par TheMealDB, en suffixe de l'adresse (phase 6, 2.7). */
enum class MealImageSize(val suffix: String) {
    THUMBNAIL("/medium"),
    LARGE("/large")
}

/**
 * Image d'une recette, recadrée au centre. Le visuel de remplacement reste dessous :
 * il est visible pendant le chargement, sans connexion ou si l'image n'existe pas (D-067).
 * L'image est décorative : le titre est toujours écrit à côté.
 */
@Composable
fun MealImage(
    url: String?,
    size: MealImageSize,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.outlineVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_restaurant),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(32.dp)
        )
        if (url != null) {
            AsyncImage(
                model = url + size.suffix,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
