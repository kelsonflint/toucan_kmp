package com.kelson.toucan.network.messages

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

/**
 * Utility object for serializing and deserializing [GameMessage] objects.
 *
 * Uses kotlinx.serialization with lenient settings to handle
 * minor protocol version differences gracefully.
 */
object MessageSerializer {

    /**
     * JSON configuration for message serialization.
     * - ignoreUnknownKeys: Allows older clients to work with newer servers
     * - encodeDefaults: Ensures all fields are serialized for clarity
     * - prettyPrint: Disabled for compact network transmission
     */
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
        classDiscriminator = "type"
    }

    /**
     * Encode a [GameMessage] to a JSON string.
     */
    fun encode(message: GameMessage): String {
        return json.encodeToString(message)
    }

    /**
     * Decode a JSON string to a [GameMessage].
     *
     * @throws kotlinx.serialization.SerializationException if the JSON is invalid
     */
    fun decode(jsonString: String): GameMessage {
        return json.decodeFromString(jsonString)
    }

    /**
     * Safely decode a JSON string, returning null on failure.
     */
    fun decodeOrNull(jsonString: String): GameMessage? {
        return try {
            decode(jsonString)
        } catch (e: Exception) {
            null
        }
    }
}
