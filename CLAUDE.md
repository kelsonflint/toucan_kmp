Below is a **clean, complete, professional context file** summarizing the entire Toucan project, including domain, data, UI, KMP structure, and architectural decisions.
You can drop this into your repo as `CONTEXT.md`.

---

# **TOUCAN — Project Context & Architecture Overview**

*Last Updated: 2025-12*

---

## **1. Project Summary**

**Toucan** is a party game mobile app built using **Kotlin Multiplatform (KMP)** with **Compose Multiplatform** for shared UI.
The app features multiple game modes for groups, from drinking games to trivia battles to charades.

The app consists of:

* A **shared Kotlin Multiplatform domain layer**
* A **shared Compose Multiplatform UI** (Android + iOS)
* Multiple **game modes** with distinct gameplay mechanics
* A simple but scalable **architecture** that manages turns, decks, and game state

---

## **1.1 Game Modes**

| Mode | Display Name | Description | Min Players |
|------|--------------|-------------|-------------|
| `ToucanDrink` | Toucan Party | Classic drinking game with prompts and minigames | 2 |
| `ToucanCharades` | Act Tou | Phone-on-forehead guessing game with tilt detection | 2 |
| `ItTakesTou` | It Takes Tou | 2-player intimate questions for couples/close friends | 2 (max 2) |
| `ToucanDiscuss` | Toucan Talk | Discussion prompts with 3 topics shown at once | 2 |
| `ToucanTrivia` | Toucan Trivia | Jeopardy-style team trivia battle | 4 |

### **Toucan Trivia Details**

A team-based trivia game inspired by Jeopardy:

* Players split into two teams during setup
* One person acts as HOST (reads questions, marks answers)
* Jeopardy-style board with 6 categories × 5 questions (100-500 points)
* **Anyone can answer** - first team to shout the correct answer wins
* After revealing the answer, HOST marks: Team 1 correct, Team 2 correct, or Nobody
* The team that answers correctly picks the next question
* If nobody gets it right, the other team picks
* Game ends when all questions are answered

**Trivia Files:**
- `TriviaViewModel.kt` - Team management, scoring, board state
- `TriviaGameScreen.kt` - Full Jeopardy UI
- `Trivia.kt` - Domain models (TriviaQuestion, TriviaCategory, TriviaDeck, Team)
- `TriviaJson.kt` - JSON serialization models
- Decks: `general_knowledge.json`, `pop_culture.json`, `science_nature.json`

---

# **2. Core Domain Concepts**

### **2.1 Player**

A simple string name.

### **2.2 Prompt**

A sealed hierarchy describing game prompts.
Prompts interpolate player names based on `numTargets`.

Types supported:

* `NormalPrompt(text, numTargets)`
* `MinigamePrompt(text, numTargets)`
* `VirusPrompt(text, secondary)`

All implement:

```kotlin
sealed interface Prompt {
    val type: PromptType
    val numTargets: Int
}
```

### **2.3 PromptType**

```kotlin
enum class PromptType {
    Normal,
    Minigame,
    Virus,
    Spotlight,     // Hot seat, theatrical attention (Phase 1 - 2026-04)
    Challenge,     // Competitive head-to-head (Phase 1 - 2026-04)
    WildCard,      // Unpredictable surprises (Phase 1 - 2026-04)
    Punishment,    // TODO: Migrate to Challenge
    Spicy          // TODO: Migrate to Spotlight
}
```

**New Prompt Types (Added April 2026):**
- **Spotlight**: One player becomes the center of attention for a hot-seat moment
- **Challenge**: Two or more players compete in head-to-head battles
- **Wild Card**: Adds unpredictability and mystery to the game flow

### **2.4 PromptJson Format**

Used for loading prompts from bundled JSON.

Example:

```json
{
  "type": "normal",
  "numTargets": 2,
  "text": "%s, kiss %s's butt or drink 2 times"
}
```

Virus example:

```json
{
  "type": "virus",
  "text": "Time to spin the bottle!",
  "secondary": "Spin the bottle game is over!"
}
```

### **2.5 PromptDeck**

Deck metadata + parsed prompt list:

```kotlin
data class PromptDeck(
    val id: String,
    val name: String,
    val description: String,
    val prompts: List<Prompt>
)
```

### **2.6 GameEngine**

Responsible for:

* Randomizing turns
* Drawing prompts
* Interpolating player names
* Handling virus state (active virus + curing prompt)
* Determining when the game ends

API:

```kotlin
class GameEngine(
    deck: PromptDeck,
    players: List<String>
) {
    fun startGame(): PromptResult
    fun nextTurn(): PromptResult?
}
```

`PromptResult` includes `.text` and other metadata if required later.

---

# **3. KMP Layer Structure**

```
shared/
  ├─ src/
  │   ├─ commonMain/
  │   │    ├─ domain/
  │   │    │    ├─ models/
  │   │    │    ├─ engine/
  │   │    ├─ data/
  │   │    │    ├─ DeckRepository.kt
  │   │    ├─ util/
  │   ├─ androidMain/
  │   │    └─ json loading via context.assets
  │   ├─ iosMain/
  │        └─ json loading via NSBundle
  ├─ build.gradle.kts
```

### **3.1 DeckRepository**

Loads JSON decks via an `expect/actual` loader:

```kotlin
expect suspend fun loadDeckJson(deckId: String): DeckJson
```

`androidMain` loads from assets
`iosMain` loads from the app bundle

---

# **4. App Architecture (Compose Multiplatform)**

### **4.1 Screens**

**Common Screens:**
* **HomeScreen** — Start, navigation entry point
* **GameModeSelectionScreen** — Choose which game mode to play
* **PlayerSetupScreen** — Input list of player names
* **DeckSelectionScreen** — Choose which deck to play

**Game Mode Screens:**
* **GameScreen** — ToucanDrink and ItTakesTou modes
* **CharadesGameScreen** — Phone-on-forehead with tilt detection
* **DiscussionGameScreen** — 3-topic selection with expand animation
* **TriviaGameScreen** — Jeopardy-style team trivia

**Shared Components:**
* **WaterReminderDialog** — Reminds players to hydrate on "Play Again"

### **4.2 Compose Navigation**

NavGraph flow:

```
home → gameModeSelection → playerSetup → deckSelection → game
```

Routes defined in `ui/navigation/Routes.kt`:
* `HomeRoute`
* `GameModeSelectionRoute`
* `PlayerSetupRoute(gameModeId)`
* `DeckSelectionRoute(gameModeId)`
* `GameRoute(gameModeId, deckId)`

### **4.3 ViewModels**

Each game mode has its own ViewModel with sealed class UI states:

| ViewModel | Game Mode | Key States |
|-----------|-----------|------------|
| `GameViewModel` | ToucanDrink, ItTakesTou | Loading, GetReady, Active, GameOver |
| `CharadesViewModel` | ToucanCharades | Loading, GetReady, Playing, RoundOver, GameOver |
| `DiscussionViewModel` | ToucanDiscuss | Loading, GetReady, SelectingTopic, ViewingTopic, GameOver |
| `TriviaViewModel` | ToucanTrivia | Loading, TeamSetup, GetReady, SelectingQuestion, ShowingQuestion, RevealingAnswer, GameOver |

All ViewModels use `StateFlow<UiState>` for reactive UI updates.

### **4.4 Utility Functions**

* `isLandscape()` — Checks device orientation for responsive layouts
* `rememberTiltSensor()` — Platform-specific tilt detection for charades
* `rememberOrientationLock()` — Locks screen orientation during charades

---

# **5. iOS Integration**

The app uses **Compose Multiplatform** for shared UI across Android and iOS.
Platform-specific code uses `expect/actual` pattern for:
* Tilt sensor detection
* Orientation locking
* Resource loading

---

# **6. Bundled JSON Decks**

All decks are stored in Compose Resources:

```
composeApp/src/commonMain/composeResources/files/decks/
├── toucan_drink/
│   ├── getting_started.json
│   ├── bar_night.json
│   ├── getting_crazy.json
│   ├── spicy.json
│   ├── bro_down.json
│   └── minigames_madness.json
├── it_takes_tou/
│   ├── getting_closer.json
│   ├── deep_dive.json
│   └── heart_to_heart.json
├── toucan_discuss/
│   ├── philosophy.json
│   ├── would_you_rather.json
│   └── hot_takes.json
├── toucan_charades/
│   ├── movies.json
│   ├── celebrities.json
│   ├── actions.json
│   ├── animals.json
│   ├── food.json
│   └── girls_night.json
└── toucan_trivia/
    ├── general_knowledge.json
    ├── pop_culture.json
    └── science_nature.json
```

### **Deck JSON Formats**

**Prompt Deck** (ToucanDrink, ItTakesTou, ToucanDiscuss, ToucanCharades):
```json
{
  "id": "deck_id",
  "name": "Deck Name",
  "description": "Deck description",
  "prompts": [
    { "type": "normal", "text": "Prompt text", "numTargets": 1 }
  ]
}
```

**Trivia Deck** (ToucanTrivia):
```json
{
  "id": "deck_id",
  "name": "Deck Name",
  "description": "Deck description",
  "categories": [
    {
      "name": "Category Name",
      "questions": [
        { "question": "Q?", "answer": "A", "points": 100 },
        { "question": "Q?", "answer": "A", "points": 200 },
        { "question": "Q?", "answer": "A", "points": 300 },
        { "question": "Q?", "answer": "A", "points": 400 },
        { "question": "Q?", "answer": "A", "points": 500 }
      ]
    }
  ]
}
```

---

# **7. UI Themes**

### **ToucanTheme (Android)**

Green background:

```
#9ad494
```

Custom typography + rounded corners.

### **ToucanTheme (iOS)**

Mirrors Android palette and spacing.

---

# **8. High-Level Workflow**

1. User opens the app
2. Selects a game mode
3. Adds players (some modes have min/max requirements)
4. Selects a deck
5. Game-specific flow begins:
   * **ToucanDrink/ItTakesTou**: Pass phone around, reveal prompts
   * **ToucanCharades**: Phone on forehead, tilt to score
   * **ToucanDiscuss**: Pick from 3 topics, discuss as group
   * **ToucanTrivia**: Teams compete on Jeopardy-style board
6. Game ends when deck/board is exhausted
7. Show GameOver screen with option to play again

---

# **9. Long-Term Extension Points**

* More prompt types (penalties, vote prompts, timed prompts)
* In-app deck marketplace
* Online multiplayer
* "Creator mode" for custom decks
* Analytics for deck usage
* Animation and haptic feedback for prompt reveals
* Additional trivia categories and decks
* Daily/weekly trivia challenges

---

# **10. Project Philosophy**

* Make **shared code** own all core logic
* Make the app feel **native** on each platform
* Keep UI structure **simple and modular**
* Optimize for **velocity**, not premature complexity
* Allow the domain to grow without UI rewrites

---

# **11. File Structure**

```
composeApp/src/commonMain/kotlin/com/kelson/toucan/
├── App.kt                          # Main navigation graph
├── data/
│   ├── DeckRepository.kt           # Loads prompt decks + trivia decks
│   ├── DeckJson.kt                 # Prompt deck JSON models
│   ├── TriviaJson.kt               # Trivia deck JSON models
│   └── PlayerRepository.kt         # Stores player list
├── domain/
│   ├── models/
│   │   ├── GameMode.kt             # Enum of all game modes
│   │   ├── Prompt.kt               # Sealed class for prompt types
│   │   ├── Trivia.kt               # TriviaQuestion, TriviaCategory, Team
│   │   └── DeckInfo.kt             # Deck metadata
│   ├── engine/
│   │   └── GameEngine.kt           # Turn management, prompt interpolation
│   ├── orientation/
│   │   └── OrientationLock.kt      # expect/actual for screen lock
│   └── sensor/
│       └── TiltSensor.kt           # expect/actual for accelerometer
└── ui/
    ├── components/
    │   └── WaterReminderDialog.kt  # Hydration reminder popup
    ├── navigation/
    │   └── Routes.kt               # Type-safe navigation routes
    ├── screens/
    │   ├── HomeScreen.kt
    │   ├── GameModeSelectionScreen.kt
    │   ├── PlayerSetupScreen.kt
    │   ├── DeckSelectionScreen.kt
    │   ├── GameScreen.kt           # ToucanDrink, ItTakesTou
    │   ├── CharadesGameScreen.kt   # ToucanCharades
    │   ├── DiscussionGameScreen.kt # ToucanDiscuss
    │   └── TriviaGameScreen.kt     # ToucanTrivia
    ├── viewmodel/
    │   ├── GameViewModel.kt
    │   ├── CharadesViewModel.kt
    │   ├── DiscussionViewModel.kt
    │   └── TriviaViewModel.kt
    ├── theme/
    │   └── ToucanTheme.kt
    └── utils/
        └── OrientationUtils.kt     # isLandscape() helper
```
