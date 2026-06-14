package com.gameteract.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset

/**
 * Creates the "wow factor" prototype background:
 * A dark void background with a subtle, glowing violet cyber-grid.
 */
fun Modifier.cyberBackground(): Modifier = this.then(
    Modifier
        .background(DeepVoid)
        .drawBehind {
            val gridSpacing = 90f // Spacing between grid lines
            val gridColor = ElectricViolet.copy(alpha = 0.05f)
            val strokeWidth = 3f

            // Draw vertical lines
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokeWidth
                )
                x += gridSpacing
            }

            // Draw horizontal lines
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth
                )
                y += gridSpacing
            }
        }
)
