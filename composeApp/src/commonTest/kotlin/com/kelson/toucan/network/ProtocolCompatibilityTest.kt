package com.kelson.toucan.network

import com.kelson.toucan.network.messages.ErrorCode
import com.kelson.toucan.network.messages.GameMessage
import com.kelson.toucan.network.messages.MessageSerializer
import com.kelson.toucan.network.messages.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Wire-format checks for the reconnect/rejoin additions. */
class ProtocolCompatibilityTest {

    @Test
    fun joinRequest_withToken_roundTrips() {
        val original = GameMessage.JoinRequest("Sam", "toucan", rejoinToken = "abc123")
        assertEquals(original, MessageSerializer.decode(MessageSerializer.encode(original)))
    }

    @Test
    fun oldClientJoinRequest_withoutToken_stillDecodes() {
        val oldJson = """{"type":"join_request","playerName":"Sam","avatar":"toucan"}"""
        val decoded = MessageSerializer.decode(oldJson) as GameMessage.JoinRequest
        assertEquals("Sam", decoded.playerName)
        assertNull(decoded.rejoinToken)
    }

    @Test
    fun oldServerWelcome_withoutToken_stillDecodes() {
        val oldJson = """{"type":"welcome","playerId":"p1","serverVersion":"1.0"}"""
        val decoded = MessageSerializer.decode(oldJson) as GameMessage.Welcome
        assertEquals("p1", decoded.playerId)
        assertNull(decoded.rejoinToken)
    }

    @Test
    fun playerConnectionChanged_roundTrips() {
        val original = GameMessage.PlayerConnectionChanged("p1", isConnected = false)
        assertEquals(original, MessageSerializer.decode(MessageSerializer.encode(original)))
    }

    @Test
    fun newErrorCodes_roundTrip() {
        for (code in listOf(ErrorCode.KICKED, ErrorCode.INVALID_NAME, ErrorCode.GAME_IN_PROGRESS)) {
            val original = GameMessage.Error(code, "x")
            assertEquals(original, MessageSerializer.decode(MessageSerializer.encode(original)))
        }
    }

    @Test
    fun player_defaultsToConnected_andOldJsonDecodes() {
        val oldJson = """{"id":"p1","name":"Sam"}"""
        val player = MessageSerializer.json.decodeFromString(Player.serializer(), oldJson)
        assertTrue(player.isConnected)
    }
}
