package com.kelson.toucan

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.data.UnlockRepository
import com.kelson.toucan.domain.purchase.LocalPurchaseManager
import com.kelson.toucan.domain.purchase.ProductState
import com.kelson.toucan.domain.purchase.PurchaseManager
import com.kelson.toucan.domain.purchase.rememberPurchaseManager
import com.kelson.toucan.ui.components.AgeVerificationDialog
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kelson.toucan.data.PlayerRepository
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.domain.engine.GameEngine
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.multiplayer.GameState
import com.kelson.toucan.domain.multiplayer.handlers.PartyModeHandler
import com.kelson.toucan.domain.multiplayer.handlers.MafiaModeHandler
import com.kelson.toucan.domain.multiplayer.handlers.MafiaPlayerInfo
import com.kelson.toucan.domain.multiplayer.handlers.FunnyBirdsModeHandler
import com.kelson.toucan.domain.multiplayer.handlers.PlayerInfo
import com.kelson.toucan.data.FunnyBirdsRepository
import com.kelson.toucan.domain.orientation.rememberOrientationLock
import com.kelson.toucan.domain.sensor.rememberTiltSensor
import com.kelson.toucan.ui.navigation.*
import com.kelson.toucan.ui.screens.*
import com.kelson.toucan.ui.screens.menus.DeckSelectionScreen
import com.kelson.toucan.ui.screens.menus.GameModeSelectionScreen
import com.kelson.toucan.ui.screens.menus.PlayerSetupScreen
import com.kelson.toucan.ui.screens.multiplayer.*
import com.kelson.toucan.ui.theme.ToucanTheme
import com.kelson.toucan.ui.viewmodel.multiplayer.LobbyViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    // One Play Billing connection for the whole app (Android). Screens read it through
    // LocalPurchaseManager so prices are loaded before a purchase dialog opens.
    val sharedBilling: PurchaseManager? = if (getPlatform().isAndroid) rememberPurchaseManager() else null

    CompositionLocalProvider(LocalPurchaseManager provides sharedBilling) {
    ToucanTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val navController = rememberNavController()
            val playerRepository = remember { PlayerRepository.getInstance() }
            // Use singleton to survive app backgrounding and maintain multiplayer connections
            val lobbyViewModel = remember { LobbyViewModel.getInstance() }
            val settingsRepository = remember { SettingsRepository.getInstance() }
            val ageVerified by settingsRepository.ageVerified.collectAsState()

            if (!ageVerified) {
                AgeVerificationDialog(
                    onConfirm = { settingsRepository.setAgeVerified(true) }
                )
            }

            // Android: keep premium in sync with Google Play. This restores access after a reinstall
            // and picks up purchases that complete while the app is closed (e.g. pending approvals).
            if (sharedBilling != null) {
                LaunchedEffect(sharedBilling) {
                    sharedBilling.initialize()
                    sharedBilling.productState.collect { state ->
                        if (state is ProductState.Purchased) {
                            UnlockRepository.getInstance().unlockPremium()
                        }
                    }
                }
            }

            val orientationLock = rememberOrientationLock()

            // Ensure orientation is unlocked when app starts or returns to navigation
            DisposableEffect(Unit) {
                orientationLock.unlock()
                onDispose { }
            }

            NavHost(
                navController = navController,
                startDestination = HomeRoute
            ) {
                composable<HomeRoute> {
                    // Ensure portrait mode when on home screen
                    DisposableEffect(Unit) {
                        orientationLock.unlock()
                        onDispose { }
                    }

                    HomeScreen(
                        onStartGame = {
                            navController.navigate(GameModeSelectionRoute)
                        },
                        onMultiplayer = {
                            navController.navigate(MultiplayerMenuRoute)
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
                    // Ensure portrait mode when selecting game mode
                    DisposableEffect(Unit) {
                        orientationLock.unlock()
                        onDispose { }
                    }

                    GameModeSelectionScreen(
                        onSelectMode = { mode ->
                            // Deck selection comes first; modes that need players
                            // (Toucan Party) ask for them after a deck is picked.
                            navController.navigate(DeckSelectionRoute(mode.id))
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
                        deckId = route.deckId,
                        onContinue = {
                            val deckId = route.deckId
                            if (deckId != null) {
                                // Replace Player Setup and Deck Selection with a Deck Selection that
                                // remembers the chosen deck, so Back from the game lands on it.
                                navController.popBackStack()
                                navController.popBackStack()
                                navController.navigate(DeckSelectionRoute(route.gameModeId, deckId))
                                navController.navigate(GameRoute(route.gameModeId, deckId))
                            } else {
                                navController.navigate(DeckSelectionRoute(route.gameModeId))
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

                composable<DeckSelectionRoute> { backStackEntry ->
                    val route: DeckSelectionRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }
                    val players = playerRepository.getPlayers()

                    // Ensure portrait mode when selecting deck
                    DisposableEffect(Unit) {
                        orientationLock.unlock()
                        onDispose { }
                    }

                    DeckSelectionScreen(
                        gameMode = gameMode,
                        players = players,
                        currentDeckId = route.currentDeckId,
                        onSelectDeck = { deckId ->
                            if (gameMode.requiresPlayerSetup) {
                                // Party: pick players after the deck
                                navController.navigate(PlayerSetupRoute(route.gameModeId, deckId))
                            } else {
                                // Replace current DeckSelectionRoute with one that has currentDeckId
                                // so when user presses back from game, the correct collection is expanded
                                navController.popBackStack()
                                navController.navigate(DeckSelectionRoute(route.gameModeId, deckId))
                                navController.navigate(GameRoute(route.gameModeId, deckId))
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

                composable<GameRoute> { backStackEntry ->
                    val route: GameRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }
                    val players = playerRepository.getPlayers()

                    when (gameMode) {
                        GameMode.ToucanTrivia -> {
                            // Ensure portrait mode for trivia
                            DisposableEffect(Unit) {
                                orientationLock.unlock()
                                onDispose { }
                            }

                            TriviaGameScreen(
                                deckId = route.deckId,
                                players = players,
                                onPlayAgain = {
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId, route.deckId), false)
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
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId, route.deckId), false)
                                },
                                onExit = {
                                    orientationLock.unlock()
                                    navController.popBackStack(HomeRoute, false)
                                }
                            )
                        }
                        GameMode.ToucanDiscuss -> {
                            // Ensure portrait mode for discussion
                            DisposableEffect(Unit) {
                                orientationLock.unlock()
                                onDispose { }
                            }

                            DiscussionGameScreen(
                                deckId = route.deckId,
                                onPlayAgain = {
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId, route.deckId), false)
                                },
                                onExit = {
                                    navController.popBackStack(HomeRoute, false)
                                }
                            )
                        }
                        else -> {
                            // Ensure portrait mode for other game modes
                            DisposableEffect(Unit) {
                                orientationLock.unlock()
                                onDispose { }
                            }

                            GameScreen(
                                gameMode = gameMode,
                                deckId = route.deckId,
                                players = players,
                                onPlayAgain = {
                                    navController.popBackStack(DeckSelectionRoute(route.gameModeId, route.deckId), false)
                                },
                                onExit = {
                                    navController.popBackStack(HomeRoute, false)
                                }
                            )
                        }
                    }
                }

                // Multiplayer routes
                composable<MultiplayerMenuRoute> {
                    MultiplayerMenuScreen(
                        onHostGame = {
                            navController.navigate(HostGameModeSelectionRoute)
                        },
                        onJoinGame = {
                            navController.navigate(JoinLobbyRoute)
                        },
                        onOpenSettings = {
                            navController.navigate(SettingsRoute)
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<HostGameModeSelectionRoute> {
                    GameModeSelectionScreen(
                        onSelectMode = { mode ->
                            if (mode.requiresDeckSelection) {
                                // Go to deck selection for hosting
                                navController.navigate(HostDeckSelectionRoute(mode.id))
                            } else {
                                // Skip deck selection - go directly to lobby
                                navController.navigate(HostLobbyRoute(mode.id, "none"))
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(SettingsRoute)
                        },
                        onBack = {
                            navController.popBackStack()
                        },
                        isMultiplayer = true
                    )
                }

                composable<HostDeckSelectionRoute> { backStackEntry ->
                    val route: HostDeckSelectionRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }

                    DeckSelectionScreen(
                        gameMode = gameMode,
                        players = emptyList(), // Players will join in lobby
                        currentDeckId = route.currentDeckId,
                        onSelectDeck = { deckId ->
                            // Replace current HostDeckSelectionRoute with one that has currentDeckId
                            // so when user presses back from lobby/game, the correct collection is expanded
                            navController.popBackStack()
                            navController.navigate(HostDeckSelectionRoute(route.gameModeId, deckId))
                            navController.navigate(HostLobbyRoute(route.gameModeId, deckId))
                        },
                        onOpenSettings = {
                            navController.navigate(SettingsRoute)
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<HostLobbyRoute> { backStackEntry ->
                    val route: HostLobbyRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }

                    HostLobbyScreen(
                        gameMode = gameMode,
                        deckId = route.deckId,
                        viewModel = lobbyViewModel,
                        onGameStart = {
                            // Navigate to multiplayer game
                            navController.navigate(MultiplayerGameRoute(route.gameModeId, route.deckId, isHost = true))
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<JoinLobbyRoute> {
                    JoinLobbyScreen(
                        viewModel = lobbyViewModel,
                        onJoined = { lobbyName, host, port ->
                            navController.navigate(LobbyWaitingRoute(lobbyName, host, port))
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<LobbyWaitingRoute> { backStackEntry ->
                    val route: LobbyWaitingRoute = backStackEntry.toRoute()

                    LobbyWaitingScreen(
                        viewModel = lobbyViewModel,
                        onGameStart = { gameModeId, deckId ->
                            // Navigate to multiplayer game as client
                            navController.navigate(MultiplayerGameRoute(gameModeId, deckId, isHost = false))
                        },
                        onLeave = {
                            navController.popBackStack(JoinLobbyRoute, false)
                        }
                    )
                }

                composable<MultiplayerGameRoute> { backStackEntry ->
                    val route: MultiplayerGameRoute = backStackEntry.toRoute()
                    val gameMode = GameMode.entries.first { it.id == route.gameModeId }

                    // Get player names from ViewModel (captured before state change)
                    val playerNames = remember {
                        lobbyViewModel.getPlayerNames()
                    }
                    val playerCount = playerNames.size

                    when (gameMode) {
                        GameMode.ToucanMafia -> {
                            // Mafia game mode
                            if (route.isHost) {
                                val engineState = remember { mutableStateOf<com.kelson.toucan.domain.multiplayer.MultiplayerGameEngine?>(null) }
                                val gameState by engineState.value?.gameState?.collectAsState() ?: remember { mutableStateOf<GameState?>(null) }
                                val players = remember { lobbyViewModel.getPlayers() }
                                val myPlayerId = remember { players.firstOrNull { it.isHost }?.id ?: players.firstOrNull()?.id ?: "unknown" }

                                LaunchedEffect(Unit) {
                                    val playerInfos = players.map { player ->
                                        MafiaPlayerInfo(
                                            id = player.id,
                                            name = player.name,
                                            isBot = player.isBot
                                        )
                                    }
                                    val handler = MafiaModeHandler.create(playerInfos)
                                    engineState.value = lobbyViewModel.createMultiplayerEngine(handler)
                                }

                                MafiaGameScreen(
                                    gameState = gameState,
                                    myPlayerId = myPlayerId,
                                    isHost = true,
                                    onAction = { action, data ->
                                        engineState.value?.onPlayerAction("host", action, data)
                                    },
                                    onExit = {
                                        lobbyViewModel.stopHosting()
                                        navController.popBackStack(HomeRoute, false)
                                    },
                                    onPlayAgain = {
                                        // Mafia doesn't use decks, go back to lobby
                                        navController.popBackStack(HostLobbyRoute(route.gameModeId, "none"), false)
                                    }
                                )
                            } else {
                                val clientState = remember { mutableStateOf<com.kelson.toucan.domain.multiplayer.MultiplayerGameClient?>(null) }
                                val gameState by clientState.value?.gameState?.collectAsState() ?: remember { mutableStateOf<GameState?>(null) }
                                val myPlayerId = remember { lobbyViewModel.getMyPlayerId() ?: "unknown" }

                                LaunchedEffect(Unit) {
                                    clientState.value = lobbyViewModel.createMultiplayerClient()
                                }

                                MafiaGameScreen(
                                    gameState = gameState,
                                    myPlayerId = myPlayerId,
                                    isHost = false,
                                    onAction = { action, data ->
                                        clientState.value?.sendAction(action, data)
                                    },
                                    onExit = {
                                        lobbyViewModel.leaveLobby()
                                        navController.popBackStack(HomeRoute, false)
                                    },
                                    onPlayAgain = {
                                        // Clients don't have this option
                                    }
                                )
                            }
                        }
                        GameMode.FunnyBirds -> {
                            // Funny Birds game mode
                            if (route.isHost) {
                                val engineState = remember { mutableStateOf<com.kelson.toucan.domain.multiplayer.MultiplayerGameEngine?>(null) }
                                val gameState by engineState.value?.gameState?.collectAsState() ?: remember { mutableStateOf<GameState?>(null) }
                                val players = remember { lobbyViewModel.getPlayers() }
                                val myPlayerId = remember { players.firstOrNull { it.isHost }?.id ?: players.firstOrNull()?.id ?: "unknown" }

                                LaunchedEffect(Unit) {
                                    val repository = FunnyBirdsRepository()
                                    val prompts = repository.loadDeck(route.deckId)
                                    val playerInfos = players.map { PlayerInfo(it.id, it.name) }
                                    val handler = FunnyBirdsModeHandler(playerInfos, prompts)
                                    engineState.value = lobbyViewModel.createMultiplayerEngine(handler)
                                }

                                FunnyBirdsGameScreen(
                                    gameState = gameState,
                                    myPlayerId = myPlayerId,
                                    isHost = true,
                                    onAction = { action, data ->
                                        engineState.value?.onPlayerAction(myPlayerId, action, data)
                                    },
                                    onExit = {
                                        lobbyViewModel.stopHosting()
                                        navController.popBackStack(HomeRoute, false)
                                    },
                                    onPlayAgain = {
                                        navController.popBackStack(HostDeckSelectionRoute(route.gameModeId, route.deckId), false)
                                    },
                                    emoteFlow = engineState.value?.emoteReceived,
                                    onSendEmote = { emoji ->
                                        engineState.value?.sendEmote(emoji)
                                    }
                                )
                            } else {
                                val clientState = remember { mutableStateOf<com.kelson.toucan.domain.multiplayer.MultiplayerGameClient?>(null) }
                                val gameState by clientState.value?.gameState?.collectAsState() ?: remember { mutableStateOf<GameState?>(null) }
                                val connectionState by lobbyViewModel.clientConnectionState.collectAsState()
                                val myPlayerId = remember { lobbyViewModel.getMyPlayerId() ?: "unknown" }

                                LaunchedEffect(Unit) {
                                    clientState.value = lobbyViewModel.createMultiplayerClient()
                                }

                                FunnyBirdsGameScreen(
                                    gameState = gameState,
                                    myPlayerId = myPlayerId,
                                    isHost = false,
                                    onAction = { action, data ->
                                        clientState.value?.sendAction(action, data)
                                    },
                                    onExit = {
                                        lobbyViewModel.leaveLobby()
                                        navController.popBackStack(HomeRoute, false)
                                    },
                                    onPlayAgain = {
                                        // Clients don't have this option
                                    },
                                    emoteFlow = clientState.value?.emoteReceived,
                                    onSendEmote = { emoji ->
                                        clientState.value?.sendEmote(emoji)
                                    },
                                    connectionState = connectionState,
                                    onConnectionCancel = {
                                        lobbyViewModel.cancelReconnect()
                                        lobbyViewModel.leaveLobby()
                                        navController.popBackStack(HomeRoute, false)
                                    }
                                )
                            }
                        }
                        else -> {
                            // Default: DrinkMode and other modes
                            if (route.isHost) {
                                val engineState = remember { mutableStateOf<com.kelson.toucan.domain.multiplayer.MultiplayerGameEngine?>(null) }
                                val gameState by engineState.value?.gameState?.collectAsState() ?: remember { mutableStateOf<GameState?>(null) }

                                LaunchedEffect(Unit) {
                                    val deckRepository = DeckRepository()
                                    val deck = deckRepository.loadDeck(gameMode, route.deckId)
                                    val engine = GameEngine(deck, playerNames)
                                    val handler = PartyModeHandler(engine, totalPlayers = playerNames.size)
                                    val mpEngine = lobbyViewModel.createMultiplayerEngine(handler)
                                    // Phase 3: Inject engine reference for Wild Card asymmetric messaging
                                    mpEngine?.let { handler.setMultiplayerEngine(it) }
                                    engineState.value = mpEngine
                                }

                                MultiplayerGameScreen(
                                    gameState = gameState,
                                    playerCount = playerCount,
                                    isHost = true,
                                    onNextTurn = {
                                        engineState.value?.nextTurn("host")
                                    },
                                    onExit = {
                                        lobbyViewModel.stopHosting()
                                        navController.popBackStack(HomeRoute, false)
                                    },
                                    onPlayAgain = {
                                        // Navigate back to deck selection, keeping lobby alive
                                        navController.popBackStack(HostDeckSelectionRoute(route.gameModeId, route.deckId), false)
                                    },
                                    gameMode = gameMode,
                                    deckId = route.deckId,
                                    emoteFlow = engineState.value?.emoteReceived,
                                    onSendEmote = { emoji ->
                                        engineState.value?.sendEmote(emoji)
                                    }
                                )
                            } else {
                                val clientState = remember { mutableStateOf<com.kelson.toucan.domain.multiplayer.MultiplayerGameClient?>(null) }
                                val gameState by clientState.value?.gameState?.collectAsState() ?: remember { mutableStateOf<GameState?>(null) }
                                val connectionState by lobbyViewModel.clientConnectionState.collectAsState()

                                LaunchedEffect(Unit) {
                                    clientState.value = lobbyViewModel.createMultiplayerClient()
                                }

                                MultiplayerGameScreen(
                                    gameState = gameState,
                                    playerCount = playerCount,
                                    isHost = false,
                                    onNextTurn = {
                                        clientState.value?.requestNextTurn()
                                    },
                                    onExit = {
                                        lobbyViewModel.leaveLobby()
                                        navController.popBackStack(HomeRoute, false)
                                    },
                                    onPlayAgain = {
                                        // Clients don't have this option, but provide empty lambda
                                    },
                                    gameMode = gameMode,
                                    deckId = route.deckId,
                                    emoteFlow = clientState.value?.emoteReceived,
                                    onSendEmote = { emoji ->
                                        clientState.value?.sendEmote(emoji)
                                    },
                                    connectionState = connectionState,
                                    onConnectionCancel = {
                                        lobbyViewModel.cancelReconnect()
                                        lobbyViewModel.leaveLobby()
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
    }
}
