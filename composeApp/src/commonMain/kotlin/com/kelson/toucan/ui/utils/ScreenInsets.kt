package com.kelson.toucan.ui.utils

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Padding for full-screen menus.
 *
 * The app hides the OS status bar (clock, battery), which makes the system-bar top inset 0.
 * This keeps a small top margin in that case so content isn't flush against the screen edge.
 * When the status bar is visible (for example while the user swipes it down), the real inset wins
 * because [union] takes the larger value per side.
 */
val ScreenInsets: WindowInsets
    @Composable get() = WindowInsets.systemBars.union(WindowInsets(top = 16.dp))
