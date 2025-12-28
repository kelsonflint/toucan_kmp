# Feature: Custom Prompts

## Overview

Allow users to create their own prompts and inject them into existing decks or use them globally across all games.

## User Stories

1. As a player, I want to add my own inside jokes as prompts so games feel more personal
2. As a host, I want to create prompts specific to my friend group
3. As a player, I want to add custom prompts to a specific deck (e.g., add spicy prompts only to the Spicy deck)
4. As a player, I want some prompts to appear in ALL my games regardless of deck

## Data Model

### CustomPrompt

```kotlin
data class CustomPrompt(
    val id: String,                    // UUID
    val text: String,                  // Prompt text with %s placeholders
    val type: PromptType,              // Normal, Minigame, Virus, etc.
    val numTargets: Int,               // Number of %s placeholders (0-3)
    val secondary: String? = null,     // For Virus/Minigame end text
    val targetDeckId: String? = null,  // null = inject into ALL decks
    val createdAt: Long                // Timestamp for sorting
)
```

### Storage

Use multiplatform settings/preferences (e.g., `multiplatform-settings` library or `DataStore`) to persist custom prompts as JSON.

```kotlin
// Stored as JSON array in preferences
key: "custom_prompts"
value: [{ id: "...", text: "...", ... }, ...]
```

## Repository

```kotlin
class CustomPromptRepository(
    private val settings: Settings  // or DataStore
) {
    // CRUD operations
    fun getAllPrompts(): List<CustomPrompt>
    fun savePrompt(prompt: CustomPrompt)
    fun updatePrompt(prompt: CustomPrompt)
    fun deletePrompt(id: String)

    // Filtered queries
    fun getPromptsForDeck(deckId: String): List<CustomPrompt>
    fun getGlobalPrompts(): List<CustomPrompt>  // where targetDeckId == null

    // Export/Import for sharing
    fun exportToJson(): String
    fun importFromJson(json: String): Result<Int>  // returns count imported
}
```

## Integration with GameEngine

Modify deck loading to merge custom prompts:

```kotlin
// In GameEngine or DeckRepository
fun loadDeckWithCustomPrompts(
    gameMode: GameMode,
    deckId: String,
    customPromptRepo: CustomPromptRepository
): PromptDeck {
    val baseDeck = loadDeck(gameMode, deckId)

    val customPrompts = customPromptRepo.getPromptsForDeck(deckId) +
                        customPromptRepo.getGlobalPrompts()

    return baseDeck.copy(
        prompts = baseDeck.prompts + customPrompts.map { it.toPrompt() }
    )
}
```

## UI Screens

### 1. Custom Prompts List Screen

Accessed from Settings or Home screen menu.

- List of all custom prompts grouped by target deck
- Swipe to delete
- Tap to edit
- FAB to add new prompt
- Import/Export buttons in toolbar

### 2. Create/Edit Prompt Screen

Form with:
- **Text field** - The prompt text (with helper showing %s placeholder usage)
- **Type picker** - Dropdown/chips for Normal, Minigame, Virus, etc.
- **Target count** - Stepper 0-3 for number of players to interpolate
- **Secondary text** - Shown only for Virus/Minigame types
- **Target deck** - Dropdown with "All Decks" option + list of available decks
- **Preview** - Show how the prompt will look with sample names

### 3. Prompt Text Helper

Guide users on placeholder syntax:
```
Use %s where player names should appear.

Examples:
- "%s, do 10 pushups" (1 target)
- "%s and %s, arm wrestle!" (2 targets)
- "Everyone point at %s" (1 target)
```

## Edge Cases

1. **Duplicate detection** - Warn if prompt text matches existing prompt
2. **Validation** - Ensure numTargets matches count of %s in text
3. **Deck deleted** - If a deck is removed, prompts targeting it become global
4. **Migration** - Handle schema changes in stored JSON

## Future Enhancements

1. **Prompt packs** - Bundle multiple prompts for easy sharing
2. **Community prompts** - Cloud-based prompt sharing (requires backend)
3. **QR code sharing** - Generate QR code for quick prompt/pack import
4. **Prompt statistics** - Track which custom prompts get the best reactions
5. **AI prompt suggestions** - Generate prompt ideas based on theme/type

## Technical Considerations

### Multiplatform Storage Options

| Option | Pros | Cons |
|--------|------|------|
| `multiplatform-settings` | Simple API, mature | Limited query capability |
| `DataStore` | Type-safe, async | Android-first, KMP support varies |
| `SQLDelight` | Full SQL, migrations | More complex setup |
| `Realm` | Reactive, powerful | Larger dependency |

**Recommendation**: Start with `multiplatform-settings` for simplicity. Migrate to SQLDelight if query needs grow.

### JSON Schema Versioning

Include version in stored data for future migrations:

```json
{
  "version": 1,
  "prompts": [...]
}
```

## Implementation Phases

### Phase 1: Core Storage
- [ ] Add multiplatform-settings dependency
- [ ] Implement CustomPrompt model
- [ ] Implement CustomPromptRepository
- [ ] Add unit tests for repository

### Phase 2: Game Integration
- [ ] Modify GameEngine to accept custom prompts
- [ ] Update DeckRepository to merge prompts
- [ ] Test prompt injection works correctly

### Phase 3: UI
- [ ] Create Custom Prompts list screen
- [ ] Create Add/Edit prompt screen
- [ ] Add navigation from Settings
- [ ] Add prompt type selector component
- [ ] Add target deck picker component

### Phase 4: Polish
- [ ] Add validation and error messages
- [ ] Add prompt preview
- [ ] Implement export/import
- [ ] Add empty state illustrations
