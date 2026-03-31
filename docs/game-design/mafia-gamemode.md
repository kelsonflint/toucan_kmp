# Toucan Mafia - Social Deduction Party Game

## Overview
A peer-to-peer social deduction game modeled after Mafia, with a Toucan-themed narrative. Players are secretly assigned roles as either good townsfolk or evil conspirators. Through day/night cycles, discussion, and voting, players must identify and eliminate the threat before it's too late.

## Theme: "The Last Flock"
- **Good Team**: The Flock (innocent birds protecting their sanctuary)
- **Evil Team**: The Predators (infiltrators disguised as birds)
- **Narrator**: The Talking Toucan (reads morning events, guides gameplay)

---

## Game Flow

### 1. Lobby & Setup
- Host creates lobby, players join via:
  - **mDNS discovery** (same WiFi network)
  - **Share link** (host can share lobby info via text/airdrop for remote join)
- Minimum 5 players, recommended 6-12
- Host can adjust settings (timer durations, role distribution)

### 2. Character Assignment & Role Assignment (Night Zero)
- Each player is assigned a **public jungle animal character** (visible to everyone)
  - Examples: Jaguar, Parrot, Sloth, Monkey, Anaconda, Capybara, Tapir, Macaw, Toucan, Frog
  - This is how players are identified during gameplay ("The Jaguar was eliminated!")
  - Adds anonymity and fun flavor to accusations
- Each player secretly receives their **private role** (Villager, Predator, Seer, Medic)
- Predators see which animal characters are their teammates
- Brief moment for players to "wake up" and see their character + role card

### 3. Night Phase
- Screen dims, "Night falls on the sanctuary..."
- **Predators**: Vote on which player to eliminate (must reach consensus)
- **Special roles** (if enabled): Perform night actions
- Timer counts down (30-60 seconds)
- Host device processes all actions when timer ends

### 4. Morning Announcement (Synced to All Devices)
- "The Talking Toucan" narrates what happened
- Same story text appears on ALL players' devices simultaneously
- Uses animal characters for dramatic storytelling:
  - "The jungle awakens to terrible news... The Sloth was found lifeless by the river!"
  - "The Parrot squawks in terror - who could have done this?"
- Dramatic reveal with role shown (or hidden, based on settings)
- Typewriter-style text animation for dramatic effect

### 5. Day Phase - Discussion
- Open discussion period (configurable: 2-5 minutes)
- Players debate, accuse, and defend
- Anyone can nominate a suspect for trial

### 6. Day Phase - Trial & Voting
- Nominated player gives "last words" defense
- All living players vote: Guilty or Innocent
- Majority Guilty = elimination (role revealed)
- Tie or Innocent = player survives, day ends

### 7. Win Conditions
- **Flock Wins**: All Predators eliminated
- **Predators Win**: Predators equal or outnumber the Flock

### 8. Spectator Mode (Dead Players)
- Eliminated players remain in the game as spectators
- Can see all game events but cannot participate or vote
- See their own role revealed at death
- Watch until game concludes, then see all roles revealed

---

## Jungle Animal Characters (Public Identity)

Each player is randomly assigned a jungle animal character at game start. This is their **public identity** that everyone sees:

| Character | Emoji | Notes |
|-----------|-------|-------|
| Jaguar | 🐆 | Apex predator of the jungle |
| Parrot | 🦜 | Colorful and chatty |
| Sloth | 🦥 | Slow but observant |
| Monkey | 🐒 | Quick and clever |
| Anaconda | 🐍 | Silent and deadly |
| Capybara | 🦫 | Friendly and social |
| Tapir | 🐗 | Sturdy and reliable |
| Macaw | 🦅 | Brilliant plumage |
| Toucan | 🐦 | The narrator's cousin |
| Frog | 🐸 | Small but vocal |
| Iguana | 🦎 | Watchful and patient |
| Ocelot | 🐱 | Mysterious and agile |

**Usage in gameplay:**
- All voting and accusations use animal names: "I vote for the Sloth"
- Morning announcements: "The Jaguar was found dead..."
- Trial: "The Parrot stands accused!"
- Adds a layer of fun and immersion while keeping player identities anonymous

---

## Roles (Secret)

### Core Roles (Always Present)
| Role | Team | Ability |
|------|------|---------|
| **Villager** | Flock | No special ability, must use deduction |
| **Predator** | Evil | Knows other predators, votes to eliminate at night |

### Special Roles (Included)
| Role | Team | Ability |
|------|------|---------|
| **Seer** | Flock | Each night, investigate one player to learn their alignment |
| **Medic** | Flock | Each night, protect one player from elimination |

---

## Technical Architecture

### Files to Create

```
composeApp/src/commonMain/kotlin/com/kelson/toucan/
├── domain/
│   ├── models/
│   │   └── Mafia.kt           # Role, MafiaPlayer, GamePhase, etc.
│   └── multiplayer/
│       └── handlers/
│           └── MafiaModeHandler.kt  # GameModeHandler implementation
├── ui/
│   ├── screens/
│   │   └── multiplayer/
│   │       └── MafiaGameScreen.kt   # Main game UI
│   └── viewmodel/
│       └── multiplayer/
│           └── MafiaViewModel.kt    # State management
└── composeResources/
    └── files/
        └── Mafia/
            └── stories.json               # Narrative templates
```

### 1. Domain Models (`Mafia.kt`)

```kotlin
enum class MafiaTeam { FLOCK, PREDATOR }

enum class MafiaRole(
    val displayName: String,
    val team: MafiaTeam,
    val description: String,
    val hasNightAction: Boolean = false
) {
    VILLAGER("Villager", FLOCK, "An innocent member of the flock"),
    PREDATOR("Predator", PREDATOR, "Eliminate the flock one by one", true),
    SEER("Seer", FLOCK, "Investigate one player each night", true),
    MEDIC("Medic", FLOCK, "Protect one player each night", true),
    HUNTER("Hunter", FLOCK, "Take someone with you when eliminated")
}

enum class JungleCharacter(
    val displayName: String,
    val emoji: String
) {
    JAGUAR("Jaguar", "🐆"),
    PARROT("Parrot", "🦜"),
    SLOTH("Sloth", "🦥"),
    MONKEY("Monkey", "🐒"),
    ANACONDA("Anaconda", "🐍"),
    CAPYBARA("Capybara", "🦫"),
    TAPIR("Tapir", "🐗"),
    MACAW("Macaw", "🦅"),
    TOUCAN("Toucan", "🐦"),
    FROG("Frog", "🐸"),
    IGUANA("Iguana", "🦎"),
    OCELOT("Ocelot", "🐱")
}

data class MafiaPlayer(
    val id: String,
    val name: String,                          // Real player name (private)
    val character: JungleCharacter,            // Public identity shown to all
    val role: MafiaRole? = null,         // Secret role (private)
    val isAlive: Boolean = true,
    val isRoleRevealed: Boolean = false        // Role shown after elimination
)

enum class GamePhase {
    ROLE_ASSIGNMENT,
    NIGHT,
    MORNING_ANNOUNCEMENT,
    DAY_DISCUSSION,
    DAY_NOMINATION,
    DAY_TRIAL,
    DAY_VOTING,
    GAME_OVER
}

data class MafiaGameState(
    val phase: GamePhase,
    val dayNumber: Int,
    val players: List<MafiaPlayer>,
    val nightKillTarget: String? = null,
    val nominatedPlayer: String? = null,
    val votes: Map<String, Boolean> = emptyMap(), // playerId -> guilty
    val announcement: String? = null,
    val winningTeam: MafiaTeam? = null
)
```

### 2. GameModeHandler (`MafiaModeHandler.kt`)

Key responsibilities:
- Role distribution algorithm (balanced based on player count)
- Night action processing (predator votes, seer/medic actions)
- Vote tallying and elimination logic
- Win condition checking after each phase
- Story generation for morning announcements

```kotlin
class MafiaModeHandler(
    private val players: List<String>,
    private val settings: MafiaSettings
) : GameModeHandler {

    private var gameState: MafiaGameState
    private val predatorVotes = mutableMapOf<String, String>()
    private var seerTarget: String? = null
    private var medicsProtected: String? = null

    override fun onStart(): GameState = assignRoles().toNetworkState()

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        return when (action) {
            "PREDATOR_VOTE" -> handlePredatorVote(playerId, data)
            "SEER_INVESTIGATE" -> handleSeerAction(playerId, data)
            "MEDIC_PROTECT" -> handleMedicAction(playerId, data)
            "NOMINATE" -> handleNomination(playerId, data)
            "VOTE_GUILTY" -> handleVote(playerId, true)
            "VOTE_INNOCENT" -> handleVote(playerId, false)
            "ADVANCE_PHASE" -> advancePhase()
            else -> null
        }?.toNetworkState()
    }
}
```

### 3. UI State Machine (`MafiaViewModel.kt`)

```kotlin
sealed class MafiaUiState {
    data object Loading : MafiaUiState()

    data class RoleReveal(
        val myCharacter: JungleCharacter,     // Your public animal identity
        val myRole: MafiaRole,          // Your secret role
        val teammateCharacters: List<JungleCharacter>? = null  // Predators see teammate animals
    ) : MafiaUiState()

    data class Night(
        val dayNumber: Int,
        val myRole: MafiaRole,
        val canAct: Boolean,
        val hasActed: Boolean,
        val timeRemaining: Int,
        val alivePlayers: List<MafiaPlayer>
    ) : MafiaUiState()

    data class MorningAnnouncement(
        val dayNumber: Int,
        val story: String,
        val eliminatedPlayer: MafiaPlayer?
    ) : MafiaUiState()

    data class DayDiscussion(
        val dayNumber: Int,
        val timeRemaining: Int,
        val alivePlayers: List<MafiaPlayer>
    ) : MafiaUiState()

    data class Trial(
        val dayNumber: Int,
        val accusedPlayer: MafiaPlayer,
        val votes: Map<String, Boolean>,
        val myVote: Boolean?
    ) : MafiaUiState()

    data class GameOver(
        val winningTeam: MafiaTeam,
        val allPlayers: List<MafiaPlayer>,  // Roles revealed
        val daysSurvived: Int
    ) : MafiaUiState()
}
```

### 4. Network Messages

Extend existing `GameMessage` with Mafia-specific data via metadata:

```kotlin
// In GameState metadata:
metadata = mapOf(
    "gameType" to "Mafia",
    "phase" to "NIGHT",
    "dayNumber" to "2",
    "myRole" to "PREDATOR",  // Player-specific, sent individually
    "teammates" to "player2,player5",  // For predators only
    "alivePlayers" to "[{id,name,isAlive}...]",
    "announcement" to "The flock awakens...",
    "nominatedPlayer" to "player3",
    "votes" to "{player1:true,player2:false}"
)
```

### 5. Game Screen Components

```
MafiaGameScreen
├── RoleRevealCard (animated flip reveal)
├── NightPhaseScreen
│   ├── MoonAnimation
│   ├── ActionSelector (for predators/seer/medic)
│   └── WaitingIndicator (for villagers)
├── MorningAnnouncementScreen
│   ├── ToucanNarrator (animated talking toucan)
│   └── StoryText (typewriter effect)
├── DayDiscussionScreen
│   ├── PlayerCircle (shows all alive players)
│   ├── Timer
│   └── NominateButton
├── TrialScreen
│   ├── AccusedPlayerCard
│   └── VotingButtons (Guilty/Innocent)
└── GameOverScreen
    ├── WinnerAnnouncement
    └── AllRolesReveal
```

---

## Implementation Order

### Phase 1: Core Domain (Foundation)
1. Add `ToucanMafia` to `GameMode` enum with `supportsMultiplayer = true`
2. Create `Mafia.kt` with all domain models (Role, Player, GamePhase, GameState)
3. Create `MafiaModeHandler.kt` with core game logic:
   - Role assignment algorithm
   - Phase transitions (Night → Morning → Day → Vote → Night...)
   - Night action processing (Predator kill, Seer investigate, Medic protect)
   - Vote tallying and elimination
   - Win condition checking
   - Story generation for announcements

### Phase 2: Share Link Feature (Benefits All Multiplayer)
4. Create `ShareUtils.kt` with `expect/actual` for platform sharing
5. Add "Share" button to `HostLobbyScreen.kt`
6. Add "Join by IP" option to `JoinLobbyScreen.kt`

### Phase 3: Multiplayer Game Integration
7. Wire up `MafiaModeHandler` to `MultiplayerGameEngine`
8. Handle player-specific state distribution (each player sees only their role)
9. Handle spectator state for dead players
10. Add navigation routes in `App.kt` and `Routes.kt`

### Phase 4: Game UI
11. Create `MafiaViewModel.kt` with sealed UI state machine
12. Create `MafiaGameScreen.kt` with phase-based rendering:
    - **RoleRevealScreen** - Dramatic role card flip
    - **NightPhaseScreen** - Action selection for active roles, waiting for others
    - **MorningAnnouncementScreen** - Synced Talking Toucan narration
    - **DayDiscussionScreen** - Timer, player list, nominate button
    - **TrialScreen** - Accused player, Guilty/Innocent voting
    - **SpectatorOverlay** - For eliminated players watching
    - **GameOverScreen** - Winner, all roles revealed

### Phase 5: Polish & Assets
13. Create narrative templates in `stories.json`
14. Add splash art (`Mafia_splash.png`)
15. Day/night transition animations
16. Role card designs

---

## Settings & Configuration

```kotlin
data class MafiaSettings(
    val nightDuration: Int = 45,           // seconds
    val discussionDuration: Int = 180,     // seconds
    val votingDuration: Int = 30,          // seconds
    val enableSeer: Boolean = true,
    val enableMedic: Boolean = true,
    val enableHunter: Boolean = false,
    val revealRolesOnDeath: Boolean = true
)
```

## Role Distribution Algorithm

```
Players | Predators | Seer | Medic | Villagers
--------|-----------|------|-------|----------
5-6     | 1         | 1    | 0     | rest
7-8     | 2         | 1    | 1     | rest
9-10    | 2         | 1    | 1     | rest
11-12   | 3         | 1    | 1     | rest
13+     | 3-4       | 1    | 1     | rest
```

---

## Critical Files to Modify

1. **`GameMode.kt`** - Add `ToucanMafia` enum entry
2. **`App.kt`** - Add navigation routes for Mafia game flow
3. **`Routes.kt`** - Add `MafiaGameRoute`
4. **`LobbyViewModel.kt`** - Create `MafiaModeHandler` when game starts
5. **`HostLobbyScreen.kt`** - Add share button for lobby invite link

## New Files to Create

1. `domain/models/Mafia.kt`
2. `domain/multiplayer/handlers/MafiaModeHandler.kt`
3. `ui/viewmodel/multiplayer/MafiaViewModel.kt`
4. `ui/screens/multiplayer/MafiaGameScreen.kt`
5. `ui/utils/ShareUtils.kt` - Platform `expect/actual` for sharing lobby link
6. `composeResources/drawable/Mafia_splash.png` (splash art)
7. `composeResources/files/Mafia/stories.json` (narrative templates)

---

## Share Link Feature

### How It Works
1. Host taps "Share" button in lobby screen
2. Generates a link/text with lobby connection info:
   ```
   Join my Mafia game!
   Host: 192.168.1.42:8080
   Lobby: Kelson's Game

   Open Toucan app → Multiplayer → Join → Enter IP manually
   ```
3. Uses platform share sheet (Android ShareCompat, iOS UIActivityViewController)
4. Recipients can manually enter the IP in a "Join by IP" option

### Implementation
```kotlin
// expect in commonMain
expect fun shareText(text: String, title: String)

// actual in androidMain
actual fun shareText(text: String, title: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

// actual in iosMain
actual fun shareText(text: String, title: String) {
    val activityVC = UIActivityViewController(listOf(text), null)
    // Present from root view controller
}
```

### Join by IP Option
Add to `JoinLobbyScreen`:
- "Join by IP" button alongside mDNS discovery
- Simple text field for IP:port entry
- Direct connection without discovery


### Notes after playing 
- We should give every player a night action, basic villagers would be boring here.
- Let's implement some more villager roles like medic, sheriff, lookout. In the morning, the result of their action should be read to them self. 
- I would like to add another player role. The Jester is a Neutral role with its own win condition. They win if they can trick the other players into voting against you. If
  you are lynched you will attack one of your guity or abstaining voters the following night with Unstoppable Attack from the grave. 
