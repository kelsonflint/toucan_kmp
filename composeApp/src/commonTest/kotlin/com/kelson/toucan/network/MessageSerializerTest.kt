package com.kelson.toucan.network

import com.kelson.toucan.network.messages.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Unit tests for [MessageSerializer] to ensure all [GameMessage] types
 * serialize and deserialize correctly.
 */
class MessageSerializerTest {

    // ==================== PLAYER TESTS ====================

    @Test
    fun `Player serializes and deserializes correctly`() {
        val player = Player(
            id = "player_123",
            name = "Kelson",
            avatar = "toucan",
            isHost = true,
            isReady = false
        )

        val json = MessageSerializer.json.encodeToString(Player.serializer(), player)
        val decoded = MessageSerializer.json.decodeFromString(Player.serializer(), json)

        assertEquals(player, decoded)
    }

    @Test
    fun `Player with default values serializes correctly`() {
        val player = Player(id = "p1", name = "Test")
        val json = MessageSerializer.json.encodeToString(Player.serializer(), player)

        assertTrue(json.contains("\"avatar\":\"toucan\""))
        assertTrue(json.contains("\"isHost\":false"))
        assertTrue(json.contains("\"isReady\":false"))
    }

    // ==================== LOBBY MESSAGE TESTS ====================

    @Test
    fun `JoinRequest serializes with type discriminator`() {
        val message: GameMessage = GameMessage.JoinRequest(
            playerName = "TestPlayer",
            avatar = "parrot"
        )

        val json = MessageSerializer.encode(message)
        assertTrue(json.contains("\"type\":\"join_request\""))
        assertTrue(json.contains("\"playerName\":\"TestPlayer\""))
    }

    @Test
    fun `JoinRequest round-trips correctly`() {
        val original = GameMessage.JoinRequest("MyName", "flamingo")
        val json = MessageSerializer.encode(original)
        val decoded = MessageSerializer.decode(json)

        assertTrue(decoded is GameMessage.JoinRequest)
        assertEquals("MyName", (decoded as GameMessage.JoinRequest).playerName)
        assertEquals("flamingo", decoded.avatar)
    }

    @Test
    fun `PlayerJoined round-trips correctly`() {
        val player = Player("p1", "Alice", "toucan", isHost = true)
        val original = GameMessage.PlayerJoined(player)

        val json = MessageSerializer.encode(original)
        val decoded = MessageSerializer.decode(json)

        assertTrue(decoded is GameMessage.PlayerJoined)
        assertEquals(player, (decoded as GameMessage.PlayerJoined).player)
    }

    @Test
    fun `PlayerLeft round-trips with reason`() {
        val original = GameMessage.PlayerLeft("player_456", LeaveReason.KICKED)

        val json = MessageSerializer.encode(original)
        val decoded = MessageSerializer.decode(json)

        assertTrue(decoded is GameMessage.PlayerLeft)
        assertEquals("player_456", (decoded as GameMessage.PlayerLeft).playerId)
        assertEquals(LeaveReason.KICKED, decoded.reason)
    }

    @Test
    fun `LobbyState with multiple players round-trips`() {
        val players = listOf(
            Player("p1", "Alice", "toucan", isHost = true, isReady = true),
            Player("p2", "Bob", "parrot", isReady = false),
            Player("p3", "Charlie", "flamingo", isReady = true)
        )

        val original = GameMessage.LobbyState(
            lobbyId = "lobby_8080",
            lobbyName = "Fun Party",
            players = players,
            hostId = "p1",
            gameMode = "ToucanDrink",
            maxPlayers = 8
        )

        val json = MessageSerializer.encode(original)
        val decoded = MessageSerializer.decode(json)

        assertTrue(decoded is GameMessage.LobbyState)
        val lobbyState = decoded as GameMessage.LobbyState
        assertEquals(3, lobbyState.players.size)
        assertEquals("Fun Party", lobbyState.lobbyName)
        assertEquals("p1", lobbyState.hostId)
    }

    @Test
    fun `ReadyToggle round-trips`() {
        val original = GameMessage.ReadyToggle(isReady = true)
        val json = MessageSerializer.encode(original)
        val decoded = MessageSerializer.decode(json)

        assertTrue(decoded is GameMessage.ReadyToggle)
        assertEquals(true, (decoded as GameMessage.ReadyToggle).isReady)
    }

    // ==================== GAME CONTROL MESSAGE TESTS ====================

    @Test
    fun `StartGame round-trips with optional deckId`() {
        val withDeck = GameMessage.StartGame("ToucanDrink", "bar_night")
        val withoutDeck = GameMessage.StartGame("ToucanCharades", null)

        val json1 = MessageSerializer.encode(withDeck)
        val json2 = MessageSerializer.encode(withoutDeck)

        val decoded1 = MessageSerializer.decode(json1) as GameMessage.StartGame
        val decoded2 = MessageSerializer.decode(json2) as GameMessage.StartGame

        assertEquals("ToucanDrink", decoded1.gameMode)
        assertEquals("bar_night", decoded1.deckId)
        assertEquals("ToucanCharades", decoded2.gameMode)
        assertEquals(null, decoded2.deckId)
    }

    @Test
    fun `GameStarting round-trips`() {
        val original = GameMessage.GameStarting(countdown = 3, gameMode = "ToucanTrivia")
        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.GameStarting)
        assertEquals(3, (decoded as GameMessage.GameStarting).countdown)
    }

    @Test
    fun `GameEnded round-trips with reason`() {
        val original = GameMessage.GameEnded(
            reason = GameEndReason.COMPLETED,
            results = "{\"winner\":\"p1\"}"
        )

        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.GameEnded)
        assertEquals(GameEndReason.COMPLETED, (decoded as GameMessage.GameEnded).reason)
        assertEquals("{\"winner\":\"p1\"}", decoded.results)
    }

    // ==================== GAME STATE MESSAGE TESTS ====================

    @Test
    fun `PromptSync round-trips with targets`() {
        val original = GameMessage.PromptSync(
            promptText = "%s, drink 3 sips!",
            promptType = "normal",
            targetPlayerIds = listOf("p1", "p2"),
            promptIndex = 5
        )

        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.PromptSync)
        val sync = decoded as GameMessage.PromptSync
        assertEquals("%s, drink 3 sips!", sync.promptText)
        assertEquals(listOf("p1", "p2"), sync.targetPlayerIds)
        assertEquals(5, sync.promptIndex)
    }

    @Test
    fun `PlayerAction round-trips`() {
        val original = GameMessage.PlayerAction(
            playerId = "p1",
            action = "completed",
            data = "{\"score\": 10}"
        )

        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.PlayerAction)
        assertEquals("completed", (decoded as GameMessage.PlayerAction).action)
    }

    @Test
    fun `NextTurn object serializes correctly`() {
        val original: GameMessage = GameMessage.NextTurn
        val json = MessageSerializer.encode(original)

        assertTrue(json.contains("\"type\":\"next_turn\""))

        val decoded = MessageSerializer.decode(json)
        assertTrue(decoded is GameMessage.NextTurn)
    }

    // ==================== SYSTEM MESSAGE TESTS ====================

    @Test
    fun `Error round-trips with code`() {
        val original = GameMessage.Error(
            code = ErrorCode.LOBBY_FULL,
            message = "Sorry, the lobby is full"
        )

        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.Error)
        assertEquals(ErrorCode.LOBBY_FULL, (decoded as GameMessage.Error).code)
    }

    @Test
    fun `Ping and Pong serialize as objects`() {
        val ping: GameMessage = GameMessage.Ping
        val pong: GameMessage = GameMessage.Pong

        val pingJson = MessageSerializer.encode(ping)
        val pongJson = MessageSerializer.encode(pong)

        assertTrue(pingJson.contains("\"type\":\"ping\""))
        assertTrue(pongJson.contains("\"type\":\"pong\""))

        assertTrue(MessageSerializer.decode(pingJson) is GameMessage.Ping)
        assertTrue(MessageSerializer.decode(pongJson) is GameMessage.Pong)
    }

    @Test
    fun `Welcome round-trips`() {
        val original = GameMessage.Welcome(
            playerId = "player_123456",
            serverVersion = "1.0"
        )

        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.Welcome)
        assertEquals("player_123456", (decoded as GameMessage.Welcome).playerId)
    }

    // ==================== ENUM TESTS ====================

    @Test
    fun `LeaveReason values serialize correctly`() {
        LeaveReason.entries.forEach { reason ->
            val message = GameMessage.PlayerLeft("p1", reason)
            val json = MessageSerializer.encode(message)
            val decoded = MessageSerializer.decode(json) as GameMessage.PlayerLeft

            assertEquals(reason, decoded.reason)
        }
    }

    @Test
    fun `GameEndReason values serialize correctly`() {
        GameEndReason.entries.forEach { reason ->
            val message = GameMessage.GameEnded(reason, null)
            val json = MessageSerializer.encode(message)
            val decoded = MessageSerializer.decode(json) as GameMessage.GameEnded

            assertEquals(reason, decoded.reason)
        }
    }

    @Test
    fun `ErrorCode values serialize correctly`() {
        ErrorCode.entries.forEach { code ->
            val message = GameMessage.Error(code, "Test error")
            val json = MessageSerializer.encode(message)
            val decoded = MessageSerializer.decode(json) as GameMessage.Error

            assertEquals(code, decoded.code)
        }
    }

    // ==================== EDGE CASE TESTS ====================

    @Test
    fun `decodeOrNull returns null for invalid JSON`() {
        val result = MessageSerializer.decodeOrNull("not valid json")
        assertEquals(null, result)
    }

    @Test
    fun `decodeOrNull returns null for unknown type`() {
        val result = MessageSerializer.decodeOrNull("""{"type":"unknown_type","data":"test"}""")
        assertEquals(null, result)
    }

    @Test
    fun `Messages with special characters round-trip`() {
        val original = GameMessage.PromptSync(
            promptText = "Hey %s! 🎉 What's your \"favorite\" drink? <test> & more",
            promptType = "normal"
        )

        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.PromptSync)
        assertEquals(original.promptText, (decoded as GameMessage.PromptSync).promptText)
    }

    @Test
    fun `Empty player list in LobbyState works`() {
        val original = GameMessage.LobbyState(
            lobbyId = "test",
            lobbyName = "Empty Lobby",
            players = emptyList(),
            hostId = ""
        )

        val decoded = MessageSerializer.decode(MessageSerializer.encode(original))

        assertTrue(decoded is GameMessage.LobbyState)
        assertTrue((decoded as GameMessage.LobbyState).players.isEmpty())
    }
}
