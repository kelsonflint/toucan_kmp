package com.kelson.toucan

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kelson.toucan.data.PlayerRepository
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.data.ThemeMode
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.orientation.rememberOrientationLock
import com.kelson.toucan.domain.sensor.rememberTiltSensor
import com.kelson.toucan.ui.navigation.*
import com.kelson.toucan.ui.screens.*
import com.kelson.toucan.ui.theme.ToucanTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    val settingsRepository = remember { SettingsRepository.getInstance() }
    val themeMode by settingsRepository.themeMode.collectAsState()
    val isSystemDark = isSystemInDarkTheme()

    val isDarkTheme = when (themeMode) {
        ThemeMode.System -> isSystemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    ToucanTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val navController = rememberNavController()
            val playerRepository = remember { PlayerRepository.getInstance() }

            NavHost(
                navController = navController,
                startDestination = HomeRoute
            ) {
                composable<HomeRoute> {
                    HomeScreen(
                        onStartGame = {
                            navController.navigate(GameModeSelectionRoute)
                        },
                        onOpenSettings = {
                            navController.navigate(SettingsRoute)
                        }
                    )
                }

                composable<SettingsRoute> {
                    SettingsScreen(
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<GameModeSelectionRoute> {
                    GameModeSelectionScreen(
                        onSelectMode = { mode ->
                            if (mode.requiresPlayerSetup) {
                                navController.navigate(PlayerSetupRoute(mode.id))
                            } else {
                                navController.navigate(DeckSelectionRoute(mode.id))
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(SettingsRoute)
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<PlayerSetupRoute> { backStackEntry ->
                    val route: PlayerSetupRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }

                    PlayerSetupScreen(
                        gameMode = gameMode,
                        playerRepository = playerRepository,
                        onContinue = {
                            navController.navigate(DeckSelectionRoute(route.gameModeId))
                        },
                        onOpenSettings = {
                            navController.navigate(SettingsRoute)
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<DeckSelectionRoute> { backStackEntry ->
                    val route: DeckSelectionRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }
                    val players = playerRepository.getPlayers()

                    DeckSelectionScreen(
                        gameMode = gameMode,
                        players = players,
                        onSelectDeck = { deckId ->
                            navController.navigate(GameRoute(route.gameModeId, deckId))
                        },
                        onOpenSettings = {
                            navController.navigate(SettingsRoute)
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<GameRoute> { backStackEntry ->
                    val route: GameRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }
                    val players = playerRepository.getPlayers()

                    when (gameMode) {
                        GameMode.ToucanTrivia -> {
                            TriviaGameScreen(
                                deckId = route.deckId,
                                players = players,
                                onPlayAgain = {
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId), false)
                                },
                                onExit = {
                                    navController.popBackStack(HomeRoute, false)
                                }
                            )
                        }
                        GameMode.ToucanCharades -> {
                            val tiltSensor = rememberTiltSensor()
                            val orientationLock = rememberOrientationLock()

                            DisposableEffect(route) {
                                tiltSensor.start()
                                onDispose {
                                    tiltSensor.stop()
                                    orientationLock.unlock()
                                }
                            }

                            CharadesGameScreen(
                                deckId = route.deckId,
                                tiltDirectionFlow = tiltSensor.tiltDirection,
                                onLockOrientation = {
                                    orientationLock.lockLandscape()
                                },
                                onUnlockOrientation = {
                                    orientationLock.unlock()
                                },
                                onPlayAgain = {
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId), false)
                                },
                                onExit = {
                                    orientationLock.unlock()
                                    navController.popBackStack(HomeRoute, false)
                                }
                            )
                        }
                        GameMode.ToucanDiscuss -> {
                            DiscussionGameScreen(
                                deckId = route.deckId,
                                onPlayAgain = {
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId), false)
                                },
                                onExit = {
                                    navController.popBackStack(HomeRoute, false)
                                }
                            )
                        }
                        else -> {
                            GameScreen(
                                gameMode = gameMode,
                                deckId = route.deckId,
                                players = players,
                                onPlayAgain = {
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId), false)
                                },
                                onExit = {
                                    navController.popBackStack(HomeRoute, false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
