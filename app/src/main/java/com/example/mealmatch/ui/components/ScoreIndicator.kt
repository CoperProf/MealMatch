package com.example.mealmatch.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mealmatch.R
import com.example.mealmatch.domain.model.MatchScore
import com.example.mealmatch.domain.model.ScoreLevel
import com.example.mealmatch.ui.theme.MealMatchTheme
import com.example.mealmatch.ui.theme.Spacing

/** Couleurs, icône et libellé d'un niveau de score. Jamais de rouge : un score bas n'est pas une erreur. */
private data class ScoreStyle(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
    val container: Color,
    val content: Color,
    val bar: Color,
    val outlined: Boolean = false
)

/** Apparence correspondant au niveau ; null (score indisponible) donne un style neutre. */
@Composable
private fun styleOf(level: ScoreLevel?): ScoreStyle {
    val colors = MaterialTheme.colorScheme
    val success = MealMatchTheme.success
    return when (level) {
        ScoreLevel.COMPLETE -> ScoreStyle(
            labelRes = R.string.score_level_complete,
            iconRes = R.drawable.ic_check_circle,
            container = success.success,
            content = success.onSuccess,
            bar = success.success
        )
        ScoreLevel.ALMOST_READY -> ScoreStyle(
            labelRes = R.string.score_level_almost_ready,
            iconRes = R.drawable.ic_check,
            container = success.successContainer,
            content = success.onSuccessContainer,
            bar = success.success
        )
        ScoreLevel.SOME_MISSING -> ScoreStyle(
            labelRes = R.string.score_level_some_missing,
            iconRes = R.drawable.ic_info,
            container = colors.secondaryContainer,
            content = colors.onSecondaryContainer,
            bar = colors.secondary
        )
        // 0 % : possible seulement sur le Détail, quand la liste ne correspond plus à la recette.
        ScoreLevel.MANY_MISSING, null -> ScoreStyle(
            labelRes = R.string.score_level_many_missing,
            iconRes = R.drawable.ic_info,
            container = Color.Transparent,
            content = colors.onSurfaceVariant,
            bar = colors.outline,
            outlined = true
        )
    }
}

/** Version compacte, sur une carte de résultats : « 4 of 5 · 80% », barre fine et étiquette. */
@Composable
fun CompactScoreIndicator(score: MatchScore, modifier: Modifier = Modifier) {
    val style = styleOf(score.level)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            text = stringResource(R.string.score_compact, score.owned, score.total, score.percent),
            style = MaterialTheme.typography.labelLarge
        )
        ScoreBar(score = score, color = style.bar, height = 6.dp)
        ScoreLabel(style)
    }
}

/** Grande version, dans la carte de score du Détail. */
@Composable
fun LargeScoreIndicator(score: MatchScore, modifier: Modifier = Modifier) {
    val style = styleOf(score.level)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            Text(
                text = stringResource(R.string.score_percent, score.percent),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(R.string.score_you_have, score.owned, score.total),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        ScoreBar(score = score, color = style.bar, height = 8.dp)
        ScoreLabel(style)
    }
}

/** La barre répète le texte : elle est ignorée par le lecteur d'écran. */
@Composable
private fun ScoreBar(score: MatchScore, color: Color, height: Dp) {
    LinearProgressIndicator(
        progress = { score.percent / 100f },
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clearAndSetSemantics {},
        color = color,
        trackColor = MaterialTheme.colorScheme.outlineVariant,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {}
    )
}

/** Libellé du niveau, précédé de son icône : le sens ne repose pas uniquement sur la couleur. */
@Composable
private fun ScoreLabel(style: ScoreStyle) {
    Surface(
        color = style.container,
        contentColor = style.content,
        shape = CircleShape,
        border = if (style.outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Icon(
                painter = painterResource(style.iconRes),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Text(text = stringResource(style.labelRes), style = MaterialTheme.typography.labelMedium)
        }
    }
}
