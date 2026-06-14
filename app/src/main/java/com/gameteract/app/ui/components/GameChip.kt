package com.gameteract.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.MidnightSlate

/**
 * A styled chip displaying a game name with a neon violet border.
 */
@Composable
fun GameChip(
    gameName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .border(
                width = 1.dp,
                color = ElectricViolet.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        color = MidnightSlate
    ) {
        Text(
            text = gameName,
            style = MaterialTheme.typography.labelMedium,
            color = ElectricViolet,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
