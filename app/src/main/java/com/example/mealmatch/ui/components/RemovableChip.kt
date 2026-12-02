package com.example.mealmatch.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.mealmatch.R

/** Puce avec une croix : ingrédient saisi ou filtre actif. Un toucher la retire (phase 3, 5.3). */
@Composable
fun RemovableChip(
    label: String,
    removeDescription: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    InputChip(
        selected = true,
        onClick = onRemove,
        label = { Text(label) },
        trailingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = removeDescription,
                modifier = Modifier.size(InputChipDefaults.IconSize)
            )
        },
        modifier = modifier
    )
}
