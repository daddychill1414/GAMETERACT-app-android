package com.gameteract.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gameteract.app.ui.theme.GtBackground
import com.gameteract.app.ui.theme.GtBorder
import com.gameteract.app.ui.theme.GtPrimary
import com.gameteract.app.ui.theme.GtSecondary
import com.gameteract.app.ui.theme.GtSurface
import com.gameteract.app.ui.theme.GtTextMuted

enum class ButtonVariant {
    PRIMARY, OUTLINE
}

@Composable
fun MinimalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    variant: ButtonVariant = ButtonVariant.PRIMARY
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "buttonScale"
    )

    val shape = RoundedCornerShape(18.dp)

    val isPrimary = variant == ButtonVariant.PRIMARY

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .shadow(
                elevation = if (enabled && isPrimary) 12.dp else 0.dp,
                shape = shape,
                spotColor = GtPrimary.copy(alpha = 0.5f)
            )
            .clip(shape)
            .background(
                if (enabled && isPrimary) Brush.horizontalGradient(listOf(GtSecondary, GtPrimary))
                else if (isPrimary) Brush.horizontalGradient(listOf(GtSurface, GtSurface))
                else SolidColor(Color.Transparent)
            )
            .border(
                width = 1.dp,
                color = if (isPrimary) Color.White.copy(alpha = 0.15f) else GtBorder,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled && !isLoading,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isLoading) "LOADING..." else text.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled && isPrimary) Color.White else if (enabled) GtPrimary else GtTextMuted,
            letterSpacing = 2.sp
        )
    }
}
