package com.gameteract.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier

/**
 * Pure brutalist minimalist background.
 * No neon grid, just stark Obsidian void.
 */
fun Modifier.cyberBackground(): Modifier = this.then(
    Modifier.background(Obsidian)
)
