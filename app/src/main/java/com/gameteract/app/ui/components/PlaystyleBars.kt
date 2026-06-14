package com.gameteract.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.gameteract.app.domain.model.PlaystyleProfile
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.NeonPurple
import com.gameteract.app.ui.theme.SurfaceElevated
import com.gameteract.app.ui.theme.TextMuted

/**
 * Animated horizontal playstyle bars showing aggression, teamwork, and strategy values.
 * Bars animate from 0 to their target value on first composition.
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlaystyleBar(
            label = "⚔️ Aggression",
            leftLabel = "Passive",
            rightLabel = "Aggressive",
            value = playstyle.aggression,
            animate = isVisible
        )
        PlaystyleBar(
            label = "🤝 Teamwork",
            leftLabel = "Solo Wolf",
            rightLabel = "Team Player",
            value = playstyle.teamwork,
            animate = isVisible
        )
        PlaystyleBar(
            label = "🧠 Strategy",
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
        animationSpec = tween(durationMillis = 800),
        label = "barAnimation"
    )

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedValue.coerceIn(0.02f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ElectricViolet, NeonPurple)
                        )
                    )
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
                color = TextMuted
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
