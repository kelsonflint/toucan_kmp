# New Deck Creation Template

This guide provides step-by-step instructions and code templates for adding new decks to Toucan.

---

## Act Tou (Charades) Deck Template

### Step 1: Create Deck JSON File

**Location:** `composeApp/src/commonMain/composeResources/files/decks/toucan_charades/DECK_ID.json`

```json
{
  "id": "DECK_ID",
  "name": "Deck Display Name",
  "description": "Brief description of what's in this deck",
  "prompts": [
    { "type": "normal", "numTargets": 0, "text": "Prompt 1" },
    { "type": "normal", "numTargets": 0, "text": "Prompt 2" },
    { "type": "normal", "numTargets": 0, "text": "Prompt 3" }
  ]
}
```

**Target:** 200 prompts for free decks, 300-400 for premium

### Step 2: Add CharadesTheme

**Location:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/ui/theme/ToucanTheme.kt`

Find the `getCharadesTheme()` function (around line 77) and add your theme:

```kotlin
fun getCharadesTheme(deckId: String): CharadesTheme {
    return when (deckId) {
        // ... existing themes ...

        "DECK_ID" -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFF______), // Dark shade - choose your base color
                Color(0xFF______), // Medium shade - lighter version
                Color(0xFF______)  // Light shade - lightest version
            ),
            textColor = Color.White // or Color(0xFF1A1A1A) for dark text
        )

        // ... rest of themes ...
    }
}
```

**Color Selection Tips:**
- Use a color picker to create a 3-shade gradient
- Ensure at least 4.5:1 contrast ratio between text and ALL gradient colors
- Test on physical device in landscape orientation
- Consider the deck's theme (e.g., ocean = blues, sports = energetic colors)

### Step 3: Add to Collection (Optional)

If this deck is part of a collection (free or premium), add it to the appropriate collection in `DeckRepository.kt`.

**Example color schemes:**
```kotlin
// Ocean/Beach theme
Color(0xFF004D6D), Color(0xFF008DBC), Color(0xFF00C6FF)

// Fire/Energy theme
Color(0xFFB71C1C), Color(0xFFFF5722), Color(0xFFFFAB40)

// Forest/Nature theme
Color(0xFF1B5E20), Color(0xFF388E3C), Color(0xFF81C784)

// Sunset/Warm theme
Color(0xFFE65100), Color(0xFFFF9800), Color(0xFFFFCC80)

// Galaxy/Space theme
Color(0xFF1A237E), Color(0xFF512DA8), Color(0xFF9575CD)
```

---

## It Takes Tou Collection Template

### Step 1: Create Deck JSON Files

**Location:** `composeApp/src/commonMain/composeResources/files/decks/it_takes_tou/DECK_ID.json`

```json
{
  "id": "DECK_ID",
  "name": "Deck Display Name",
  "description": "What kind of conversations this deck enables",
  "prompts": [
    { "type": "normal", "numTargets": 2, "text": "%s, ask %s about their childhood dreams." },
    { "type": "normal", "numTargets": 2, "text": "%s, share with %s a moment that changed you." }
  ]
}
```

**Notes:**
- It Takes Tou prompts often use `numTargets: 2` for two-player prompts
- Use `%s` for player name interpolation
- Target: 200 prompts for free collections, 300-400 for premium

### Step 2: Choose Animation Style

Select the PromptType that best matches your collection's emotional tone:

| If your collection is... | Use PromptType | Background |
|--------------------------|----------------|------------|
| Gentle, calm conversations | `Normal` | Flowing waves |
| Playful, lighthearted | `Minigame` | Synthwave grid |
| Deep, growth-focused | `Virus` | Jelly blobs |
| Celebratory, positive | `BottomsUp` | Rising bubbles |
| Edgy, challenging | `Punishment` | VHS glitch |
| Intimate, intense | `Spicy` | Flame particles |

Currently, the mapping is handled by the deck itself. Document your choice in the collection description or metadata.

### Step 3: Create Collection Metadata

Add collection info to `DeckRepository.kt`:

```kotlin
DeckCollection(
    id = "collection_id",
    name = "Collection Display Name",
    description = "What makes this collection special",
    isFree = true, // or false for premium
    decks = listOf(
        // Your deck info objects
    )
)
```

---

## Toucan Drink (Party) Deck Template

### Step 1: Create Deck JSON File

**Location:** `composeApp/src/commonMain/composeResources/files/decks/toucan_drink/DECK_ID.json`

```json
{
  "id": "DECK_ID",
  "name": "Deck Display Name",
  "description": "Theme and vibe of this deck",
  "prompts": [
    {
      "type": "normal",
      "numTargets": 1,
      "text": "%s, tell us your most embarrassing moment or drink 2"
    },
    {
      "type": "minigame",
      "numTargets": 2,
      "text": "%s and %s, play rock paper scissors. Loser drinks!"
    },
    {
      "type": "virus",
      "text": "VIRUS: Everyone must speak in accents until cured!",
      "secondary": "The curse is lifted!"
    }
  ]
}
```

**Prompt Types:**
- `normal`: Standard prompts with player name interpolation
- `minigame`: Interactive challenges between players
- `virus`: Group-wide rules that stay active until cured
- `bottomsUp`: Everyone drinks together
- `punishment`: Targeted drinking challenges
- `spicy`: Adult/provocative content

**Target:** 200 prompts for free, 300-400 for premium

---

## Toucan Trivia Deck Template

### Step 1: Create Trivia Deck JSON File

**Location:** `composeApp/src/commonMain/composeResources/files/decks/toucan_trivia/DECK_ID.json`

```json
{
  "id": "DECK_ID",
  "name": "Deck Display Name",
  "description": "What topics are covered",
  "categories": [
    {
      "name": "Category Name 1",
      "questions": [
        { "question": "100 point question?", "answer": "Answer", "points": 100 },
        { "question": "200 point question?", "answer": "Answer", "points": 200 },
        { "question": "300 point question?", "answer": "Answer", "points": 300 },
        { "question": "400 point question?", "answer": "Answer", "points": 400 },
        { "question": "500 point question?", "answer": "Answer", "points": 500 }
      ]
    },
    {
      "name": "Category Name 2",
      "questions": [
        { "question": "100 point question?", "answer": "Answer", "points": 100 },
        { "question": "200 point question?", "answer": "Answer", "points": 200 },
        { "question": "300 point question?", "answer": "Answer", "points": 300 },
        { "question": "400 point question?", "answer": "Answer", "points": 400 },
        { "question": "500 point question?", "answer": "Answer", "points": 500 }
      ]
    }
    // Add 4 more categories (6 total)
  ]
}
```

**Structure:**
- Exactly 6 categories per deck
- Exactly 5 questions per category (100, 200, 300, 400, 500 points)
- 30 total questions per deck
- Difficulty should increase with point value

---

## Testing Your New Deck

### Pre-Launch Checklist

**JSON Validation:**
- [ ] File is valid JSON (use a validator)
- [ ] All required fields present
- [ ] No syntax errors
- [ ] Deck ID matches filename

**Content Quality:**
- [ ] No duplicates within deck
- [ ] Appropriate for target audience
- [ ] Spelling and grammar checked
- [ ] Player count requirements met
- [ ] Prompt count target reached

**Act Tou Specific:**
- [ ] CharadesTheme added to code
- [ ] Text readable against all gradient colors
- [ ] Tested in landscape on physical device
- [ ] Gradient colors are visually distinct from other decks

**It Takes Tou Specific:**
- [ ] PromptType/animation chosen
- [ ] Animation matches collection's emotional tone
- [ ] Tested with two players

**In-App Testing:**
- [ ] Deck loads without crashing
- [ ] Deck appears in selection menu
- [ ] Prompts display correctly
- [ ] Game flow works as expected
- [ ] Styling looks good on device

### Quick Test Commands

```bash
# Validate JSON syntax
jq empty path/to/deck.json

# Count prompts
jq '.prompts | length' path/to/deck.json

# Check for duplicates
jq '.prompts[].text' path/to/deck.json | sort | uniq -d
```

---

## Submitting Your Deck

Once your deck is tested and ready:

1. Ensure all files are in the correct locations
2. Run the app and test thoroughly
3. Document any special features or requirements
4. If premium, note pricing tier and value proposition
5. Submit PR with deck files + code changes (for Act Tou themes)

Happy deck building! 🎉
