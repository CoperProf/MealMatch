package com.example.mealmatch.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Coins arrondis de la phase 3 (section 4) : champs 4 dp, cartes 12 dp, dialogues 28 dp.
// Les boutons et les puces gardent l'arrondi total de Material 3.
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Grille d'espacement en multiples de 4 dp ; marge latérale des écrans de 16 dp. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val screenHorizontal = 16.dp
    val minTouchTarget = 48.dp
}
