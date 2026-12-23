package com.kelson.toucan.network

import com.kelson.toucan.network.messages.ErrorCode
import com.kelson.toucan.network.messages.GameEndReason
import com.kelson.toucan.network.messages.GameMessage
import com.kelson.toucan.network.messages.MessageSerializer
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/**
 * Integration tests: a real [ToucanServer] on the loopback interface, driven by raw
 * WebSocket clients so the wire protocol itself is exercised.
 *
 * These use real time (Dispatchers.Default), not the test scheduler's virtual time.
 */
class ToucanServerTest {

    private companion object {
        // One port per test so tests never fight over a socket that is still closing.
        var nextPort = 28_100
    }

    // ---------- harness ----------

    private class RawClient(private val http: HttpClient, private val port: Int) {
        lateinit var session: DefaultClientWebSocketSession

        suspend fun connect(): RawClient {
            session = http.webSocketSession(host = "127.0.0.1", port = port, path = "/game")
            return this
        }

        suspend fun send(message: GameMessage) {
            session.send(Frame.Text(MessageSerializer.encode(message)))
        }

        /** Waits for the next message of type [T], skipping others. */
        suspend inline fun <reified T : GameMessage> await(timeoutMs: Long = 5_000): T =
            withTimeout(timeoutMs) {
                while (true) {
                    val frame = session.incoming.receive()
                    if (frame is Frame.Text) {
                        val message = MessageSerializer.decodeOrNull(frame.readText())
                        if (message is T) return@withTimeout message
                    }
                }
                error("unreachable")
            }

        suspend fun join(name: String, token: String? = null): GameMessage.Welcome {
            send(GameMessage.JoinRequest(name, rejoinToken = token))
            return await<GameMessage.Welcome>()
        }
    }

    private class Fixture(val server: ToucanServer, val http: HttpClient, val port: Int) {
        suspend fun client(): RawClient = RawClient(http, port).connect()

        suspend fun waitUntil(timeoutMs: Long = 5_000, condition: () -> Boolean) {
            withTimeout(timeoutMs) { while (!condition()) delay(25) }
        }

        fun remotePlayers() = server.lobbyState.value.players.filter { !it.isHost }
    }

    private fun serverTest(maxPlayers: Int = 8, block: suspend Fixture.() -> Unit) =
        runTest(timeout = 30.seconds) {
            withContext(Dispatchers.Default) {
                val port = nextPort++
                val server = ToucanServer(port = port, lobbyName = "Test", maxPlayers = maxPlayers)
                server.start()
                server.setHostPlayer("Host")
                val http = HttpClient(CIO) { install(WebSockets) }
                try {
                    Fixture(server, http, port).block()
                } finally {
                    http.close()
                    server.stop()
                }
            }
        }

    // ---------- joining & validation ----------

    @Test
    fun join_returnsWelcomeWithRejoinToken() = serverTest {
        val welcome = client().join("Sam")
        assertNotNull(welcome.rejoinToken)
        assertTrue(welcome.rejoinToken!!.isNotBlank())
        waitUntil { remotePlayers().size == 1 }
        assertEquals("Sam", remotePlayers().single().name)
    }

    @Test
    fun duplicateNames_rejectedCaseInsensitively_includingHost() = serverTest {
        client().join("Sam")

        val dup = client()
        dup.send(GameMessage.JoinRequest("sam"))
        assertEquals(ErrorCode.NAME_TAKEN, dup.await<GameMessage.Error>().code)

        val asHost = client()
        asHost.send(GameMessage.JoinRequest("HOST"))
        assertEquals(ErrorCode.NAME_TAKEN, asHost.await<GameMessage.Error>().code)
    }

    @Test
    fun invalidNames_rejected() = serverTest {
        val blank = client()
        blank.send(GameMessage.JoinRequest("   "))
        assertEquals(ErrorCode.INVALID_NAME, blank.await<GameMessage.Error>().code)

        val tooLong = client()
        tooLong.send(GameMessage.JoinRequest("x".repeat(ToucanServer.MAX_NAME_LENGTH + 1)))
        assertEquals(ErrorCode.INVALID_NAME, tooLong.await<GameMessage.Error>().code)
    }

    @Test
    fun capacityIncludesTheHost() = serverTest(maxPlayers = 2) {
        client().join("First") // host + First = 2 seats

        val overflow = client()
        overflow.send(GameMessage.JoinRequest("Second"))
        assertEquals(ErrorCode.LOBBY_FULL, overflow.await<GameMessage.Error>().code)
    }

    @Test
    fun repeatJoinRequestOnSameSocket_doesNotCreateASecondPlayer() = serverTest {
        val a = client()
        a.join("Sam")
        a.send(GameMessage.JoinRequest("Imposter"))
        delay(300)
        assertEquals(listOf("Sam"), remotePlayers().map { it.name })
    }

    // ---------- kick ----------

    @Test
    fun kick_tellsPlayerWhyAndBlocksRejoin() = serverTest {
        val a = client()
        val welcome = a.join("Sam")
        waitUntil { remotePlayers().size == 1 }

        server.kickPlayer(welcome.playerId)

        assertEquals(ErrorCode.KICKED, a.await<GameMessage.Error>().code)
        waitUntil { remotePlayers().isEmpty() }

        val again = client()
        again.send(GameMessage.JoinRequest("Sam"))
        assertEquals(ErrorCode.KICKED, again.await<GameMessage.Error>().code)
    }

    @Test
    fun kick_removesBots() = serverTest {
        val bot = server.addBotPlayer("Bot Alpha")
        assertEquals(1, remotePlayers().size)
        server.kickPlayer(bot.id)
        assertTrue(remotePlayers().isEmpty())
    }

    // ---------- reconnect ----------

    @Test
    fun midGameDrop_keepsSeat_andTokenRestoresSamePlayer() = serverTest {
        val first = client()
        val welcome = first.join("Sam")
        waitUntil { remotePlayers().size == 1 }

        server.setGameInProgress(true)
        first.session.close()

        // Seat is held, marked disconnected - not removed.
        waitUntil { remotePlayers().singleOrNull()?.isConnected == false }

        // A stranger can't join mid-game...
        val stranger = client()
        stranger.send(GameMessage.JoinRequest("Newcomer"))
        assertEquals(ErrorCode.GAME_IN_PROGRESS, stranger.await<GameMessage.Error>().code)

        // ...but the original player can resume with their token.
        val resumed = client().join("Sam", token = welcome.rejoinToken)
        assertEquals(welcome.playerId, resumed.playerId)
        waitUntil { remotePlayers().singleOrNull()?.isConnected == true }
        assertEquals(1, remotePlayers().size)
    }

    @Test
    fun rejoinWithToken_takesOverStaleSocket_insteadOfNameTaken() = serverTest {
        val stale = client()
        val welcome = stale.join("Sam")
        waitUntil { remotePlayers().size == 1 }

        // Old socket is still "open" server-side (a zombie after e.g. a WiFi blip).
        val resumed = client().join("Sam", token = welcome.rejoinToken)

        assertEquals(welcome.playerId, resumed.playerId)
        delay(300)
        assertEquals(1, remotePlayers().size)
        assertTrue(remotePlayers().single().isConnected)
    }

    @Test
    fun unknownToken_isTreatedAsNewJoin() = serverTest {
        val welcome = client().join("Sam", token = "not-a-real-token")
        assertNotNull(welcome.rejoinToken)
        assertNotEquals("not-a-real-token", welcome.rejoinToken)
    }

    // ---------- misc ----------

    @Test
    fun emote_isStampedWithTheRealSender() = serverTest {
        val a = client()
        val aWelcome = a.join("Alice")
        val b = client()
        b.join("Bob")
        waitUntil { remotePlayers().size == 2 }

        a.send(GameMessage.Emote(playerId = "spoofed", playerName = "Host", emoji = "\uD83D\uDE00"))

        val received = b.await<GameMessage.Emote>()
        assertEquals(aWelcome.playerId, received.playerId)
        assertEquals("Alice", received.playerName)
    }

    @Test
    fun stop_tellsClientsTheHostLeft() = serverTest {
        val a = client()
        a.join("Sam")
        waitUntil { remotePlayers().size == 1 }

        server.stop()

        assertEquals(GameEndReason.HOST_LEFT, a.await<GameMessage.GameEnded>().reason)
    }
}
