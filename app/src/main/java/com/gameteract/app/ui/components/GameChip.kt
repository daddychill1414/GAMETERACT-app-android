package com.gameteract.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gameteract.app.ui.theme.GtPrimary
import com.gameteract.app.ui.theme.GtSurface
import com.gameteract.app.ui.theme.GtTextPrimary

/**
 * A sleek, glass-like chip for game names.
 */
@Composable
fun GameChip(
    gameName: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(GtSurface.copy(alpha = 0.7f))
            .border(
                width = 1.dp,
                color = GtPrimary.copy(alpha = 0.3f),
                shape = shape
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = gameName,
            style = MaterialTheme.typography.labelMedium,
            color = GtTextPrimary
        )
    }
}
