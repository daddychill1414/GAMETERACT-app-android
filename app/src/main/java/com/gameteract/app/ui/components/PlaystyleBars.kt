package com.gameteract.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gameteract.app.domain.model.PlaystyleProfile
import com.gameteract.app.ui.theme.GtPrimary
import com.gameteract.app.ui.theme.GtSecondary
import com.gameteract.app.ui.theme.GtSurface
import com.gameteract.app.ui.theme.GtTextMuted

/**
 * Animated premium horizontal playstyle bars.
 */
@Composable
fun PlaystyleBars(
    playstyle: PlaystyleProfile,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        PlaystyleBar(
            label = "Aggression",
            leftLabel = "Passive",
            rightLabel = "Aggressive",
            value = playstyle.aggression,
            animate = isVisible
        )
        PlaystyleBar(
            label = "Teamwork",
            leftLabel = "Solo",
            rightLabel = "Team",
            value = playstyle.teamwork,
            animate = isVisible
        )
        PlaystyleBar(
            label = "Strategy",
            leftLabel = "Casual",
            rightLabel = "Hardcore",
            value = playstyle.strategy,
            animate = isVisible
        )
    }
}

@Composable
private fun PlaystyleBar(
    label: String,
    leftLabel: String,
    rightLabel: String,
    value: Float,
    animate: Boolean
) {
    val animatedValue by animateFloatAsState(
        targetValue = if (animate) value else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "barAnimation"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 1.sp
            )
            Text(
                text = "${(animatedValue * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = GtPrimary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(GtSurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedValue.coerceIn(0.01f, 1f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Brush.horizontalGradient(listOf(GtSecondary, GtPrimary)))
                    .shadow(elevation = 4.dp, spotColor = GtPrimary)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelSmall,
                color = GtTextMuted
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall,
                color = GtTextMuted
            )
        }
    }
}
