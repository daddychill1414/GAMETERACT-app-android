package com.gameteract.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gameteract.app.domain.model.Platform

/**
 * Renders the emoji icon for a given gaming platform.
 */
@Composable
fun PlatformIcon(
    platform: Platform,
    modifier: Modifier = Modifier,
    size: Int = 24
) {
    Text(
        text = platform.emoji,
        fontSize = size.sp,
        modifier = modifier
    )
}
