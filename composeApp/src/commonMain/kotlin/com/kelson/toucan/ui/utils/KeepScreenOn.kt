package com.kelson.toucan.ui.utils

import androidx.compose.runtime.Composable

/**
 * Keeps the display awake while this composable is in the composition.
 *
 * The host's phone runs the multiplayer server, so a screen lock suspends the app and drops
 * every player; Act Tou is played with the phone held still on a forehead. Use this on any
 * screen where nobody touches the device for long stretches.
 */
@Composable
expect fun KeepScreenOn(enabled: Boolean = true)
