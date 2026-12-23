# Multiplayer

Local-network multiplayer: one device **hosts** (runs a WebSocket server inside the app), the
others **join**. This is the current source of truth; the original phase-by-phase build notes are
archived in [../archive/multiplayer-build/](../archive/multiplayer-build/).

## Constraints

- **Same local network only.** Discovery uses mDNS/Bonjour (`_toucan._tcp`), which does not cross
  networks. Guest WiFi / "client isolation", some hotel and corporate networks, and mobile
  hotspots with isolation will block discovery or connections. Players can fall back to joining
  by IP address (`LobbyViewModel.joinByAddress`).
- **The host phone is the server.** If the host app is suspended, killed, or loses WiFi, the game
  ends for everyone. The host (and joined players) therefore keep the screen on
  (`KeepScreenOn`). There is no host migration.
- Traffic is plain `ws://` on the LAN, default port **8080**. This is a party game, not a secure
  channel: the rejoin token only prevents accidental or casual seat takeover.
- iOS needs the Local Network permission (`NSLocalNetworkUsageDescription`, `NSBonjourServices`
  in `Info.plist`); the app warns before hosting/joining if it is missing.

## Components

| Piece | File | Runs on | Role |
|-------|------|---------|------|
| `ToucanServer` | `network/ToucanServer.kt` | host | WebSocket server, lobby, seats, tokens |
| `ToucanClient` | `network/ToucanClient.kt` | joiners | Connection, auto-reconnect, lobby mirror |
| `ServiceDiscovery` | `network/discovery/` | both | Publish (host) / browse (joiner) |
| `MultiplayerGameEngine` | `domain/multiplayer/` | host | Runs a `GameModeHandler`, broadcasts state |
| `MultiplayerGameClient` | `domain/multiplayer/` | joiners | Receives state, sends actions |
| `GameModeHandler` | `domain/multiplayer/handlers/` | host | Per-mode rules (Party, Funny Birds, Mafia) |
| `LobbyViewModel` | `ui/viewmodel/multiplayer/` | both | Singleton owning server/client for the UI |

The host plays too, as a local player with no socket (`isHost = true`). Remote players are never
the host.

## Message protocol

JSON text frames, discriminated by `"type"` (see `network/messages/GameMessage.kt`). Unknown
fields are ignored and unknown message types are dropped, so old and new builds interoperate.

| Message | Direction | Purpose |
|---------|-----------|---------|
| `join_request {playerName, avatar, rejoinToken?}` | client -> server | Join, or resume a seat |
| `welcome {playerId, rejoinToken?}` | server -> client | Identity + secret to resume later |
| `lobby_state` | server -> client | Full lobby snapshot (sent on join/rejoin) |
| `player_joined` / `player_left` | server -> all | Incremental lobby changes |
| `player_connection_changed {playerId, isConnected}` | server -> all | Seat held / restored |
| `ready_toggle` / `player_ready_changed` | both | Ready state |
| `game_starting` / `game_started` / `game_ended` | server -> all | Game lifecycle |
| `prompt_sync` | server -> client(s) | Game state to render |
| `player_action`, `next_turn`, `request_state` | client -> server | Gameplay input / resync |
| `emote` | both | Reaction; server re-stamps the sender |
| `error {code, message}` | server -> client | Rejection (see below) |
| `ping` / `pong` | both | Application heartbeat |

Error codes: `lobby_full`, `name_taken`, `invalid_name`, `game_in_progress`, `kicked`,
`not_host`, `invalid_state`, `unknown`.

## Joining

The server validates in this order:

1. Name is trimmed and must be 1-20 characters (`invalid_name`).
2. If `rejoinToken` matches a seat, that seat is restored (see Reconnecting) - skipping the
   remaining checks.
3. Name was kicked from this lobby -> `kicked`.
4. A game is running -> `game_in_progress`.
5. Seats are full -> `lobby_full`. **Seats include the host, bots and players being held for rejoin.**
6. Name already used (case-insensitive, including host and bots) -> `name_taken`.

A socket can only ever hold one player; further `join_request`s on it are ignored.

## Reconnecting

Every new player receives a random `rejoinToken` in `welcome`. The client stores it in memory.

**Server side**

- Socket drops **during a game** (`ToucanServer.setGameInProgress(true)`, which
  `MultiplayerGameEngine` sets on start and clears on game over): the player is *not* removed.
  Their seat is held for `RECONNECT_GRACE_MS` (60 s), they are marked `isConnected = false`, and
  `player_connection_changed` is broadcast.
- Socket drops **outside a game** (lobby): the player is removed immediately.
- `join_request` with a valid token: the seat is restored with the **same `playerId`**. If the old
  socket is still open server-side (a zombie not yet timed out), it is closed and replaced - the
  player is not rejected as a duplicate name. `MultiplayerGameEngine` then re-sends the current
  game state to that player.
- Grace expires: `player_left (timeout)` is broadcast and the seat is released.
- WebSocket ping every 10 s with a 20 s timeout, so dead sockets are noticed in about 30 s.

**Client side** (`ToucanClient`)

- On an unexpected drop it retries for up to **45 s** (delays 1 s, 2 s, 3 s, then 4 s), sending
  `join_request` with its token each time.
- The window only resets when the server answers `welcome`, so a server that accepts the socket
  but rejects the player cannot cause an endless retry loop.
- It stops retrying (no point) when told `kicked`, `name_taken`, `invalid_name`, `lobby_full`,
  `game_in_progress`, or when the host sends `game_ended (host_left)`.
- After `welcome` the game client sends `request_state`, so the screen catches up.

## Host controls

- **Kick:** `ToucanServer.kickPlayer(id)` sends `error(kicked)` *before* closing the socket, blocks
  the name for the rest of this lobby, and works on bots and on players whose seat is being held.
- **Stop:** `ToucanServer.stop()` (suspend) sends `game_ended (host_left)` to everyone, closes
  their sockets, then stops the engine off the main thread.
- **Start:** the host starts the game from its own UI (`LobbyViewModel.startGame`).
- Party mode lets any player advance the prompt; other modes enforce their own rules in the handler.

## Known limitations / ideas

- Handlers don't yet react to `PlayerDisconnected` / `PlayerLeft` mid-game (no auto-skip of a
  missing player, no pause). The engine only re-sends *shared* state on rejoin; per-player secrets
  (Wild Card missions, Mafia roles) are not resent.
- A kicked player can come back with a different name.
- Discovery keys lobbies by the first resolved address; a lobby whose address can't be resolved
  when it disappears may linger in the join list (suspected from the code, not reproduced).
- Fixed port 8080: two hosts on one device are impossible, but two hosts on different devices are
  fine (different IPs). A port conflict surfaces as a hosting error.
- Possible future work: host QR code / IP display for manual join, an "in progress" flag in the
  discovery TXT record, Mafia/Trivia behind a real feature flag.

## Testing

`ToucanServerTest` starts a real server on loopback and drives it with raw WebSocket clients
(join validation, capacity, kick, drop + rejoin, stale-socket takeover, emote spoofing, shutdown).
`ProtocolCompatibilityTest` pins the wire format so old and new builds keep working together.
Real-device checks (airplane-mode blip, backgrounded host, kill and relaunch) are listed in
[../release/RELEASING.md](../release/RELEASING.md).
