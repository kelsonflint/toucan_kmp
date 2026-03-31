# Deck JSON Schemas

Formal specifications for all Toucan deck JSON formats with validation rules and examples.

---

## 📋 Overview

Toucan uses two main JSON formats:
1. **Prompt Decks** - For It Takes Tou, Charades, Discussion modes
2. **Trivia Decks** - For Trivia mode

All JSON files must be valid UTF-8 encoded text.

---

## 🎯 Prompt Deck Schema

### File Location
```
composeApp/src/commonMain/composeResources/files/decks/
├── it_takes_tou/*.json
├── toucan_charades/*.json
└── toucan_discuss/*.json
```

### Schema Definition

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "required": ["id", "name", "description", "prompts"],
  "properties": {
    "id": {
      "type": "string",
      "pattern": "^[a-z0-9_]+$",
      "description": "Unique deck identifier (snake_case, must match filename)"
    },
    "name": {
      "type": "string",
      "minLength": 1,
      "maxLength": 50,
      "description": "Display name shown in UI (Title Case)"
    },
    "description": {
      "type": "string",
      "minLength": 10,
      "maxLength": 100,
      "description": "Brief deck description"
    },
    "prompts": {
      "type": "array",
      "minItems": 25,
      "items": {
        "type": "object",
        "required": ["type", "text", "numTargets"],
        "properties": {
          "type": {
            "type": "string",
            "enum": ["normal", "minigame", "game", "virus", "bottoms up", "punishment", "spicy"]
          },
          "text": {
            "type": "string",
            "minLength": 3,
            "maxLength": 200
          },
          "numTargets": {
            "type": "integer",
            "minimum": 0,
            "maximum": 5
          },
          "secondary": {
            "type": "string",
            "description": "Optional secondary text (required for virus type)"
          }
        }
      }
    }
  }
}
```

### Complete Example

```json
{
  "id": "date_night",
  "name": "Date Night",
  "description": "Playful and flirty questions for a fun date",
  "prompts": [
    {
      "type": "normal",
      "numTargets": 0,
      "text": "What was your first impression of me?"
    },
    {
      "type": "normal",
      "numTargets": 0,
      "text": "What's the most attractive thing I do without realizing it?"
    },
    {
      "type": "normal",
      "numTargets": 0,
      "text": "Where would you take me on our dream date?"
    },
    {
      "type": "spicy",
      "numTargets": 0,
      "text": "What's your biggest turn-on?"
    },
    {
      "type": "minigame",
      "numTargets": 0,
      "text": "Stare into each other's eyes for 30 seconds",
      "secondary": "Time's up! How do you feel?"
    },
    {
      "type": "virus",
      "numTargets": 0,
      "text": "Hold hands for the rest of the game",
      "secondary": "You can let go now"
    }
  ]
}
```

### Field Specifications

#### `id` (required)
- **Type:** String
- **Pattern:** `^[a-z0-9_]+$` (lowercase letters, numbers, underscores only)
- **Must match:** Filename without `.json` extension
- **Example:** `"date_night"` for file `date_night.json`

**Valid:**
```json
"id": "date_night"
"id": "getting_started"
"id": "80s_vibes"
```

**Invalid:**
```json
"id": "Date Night"        // Contains space and capitals
"id": "dateNight"         // camelCase
"id": "date-night"        // Contains hyphen
```

#### `name` (required)
- **Type:** String
- **Length:** 1-50 characters
- **Format:** Title Case recommended
- **Purpose:** Displayed in UI deck selection

**Examples:**
```json
"name": "Date Night"
"name": "Getting Started"
"name": "80s Vibes"
"name": "Pop Culture"
```

#### `description` (required)
- **Type:** String
- **Length:** 10-100 characters
- **Purpose:** Brief deck description shown in UI

**Examples:**
```json
"description": "Playful and flirty questions for a fun date"
"description": "Light questions to warm up and get to know each other"
"description": "Classic and modern films to act out"
```

#### `prompts` (required)
- **Type:** Array of Prompt objects
- **Minimum:** 25 items (recommended: 50-100)
- **Maximum:** No hard limit (practical: 300)

### Prompt Object Specification

#### `type` (required)
- **Type:** String (enum)
- **Values:**
  - `"normal"` - Standard prompt (most common)
  - `"minigame"` - Special mini-game or activity
  - `"game"` - Alias for minigame
  - `"virus"` - Ongoing effect until cured
  - `"bottoms up"` - Drinking-related prompt
  - `"punishment"` - Penalty or consequence
  - `"spicy"` - Adult/sexual content (18+)

**Examples:**
```json
{"type": "normal", "text": "What's your favorite movie?", "numTargets": 0}
{"type": "minigame", "text": "Staring contest - first to blink loses!", "numTargets": 0}
{"type": "virus", "text": "Everyone must speak in rhyme", "secondary": "Rhyme time is over!", "numTargets": 0}
{"type": "spicy", "text": "Describe your ideal romantic evening", "numTargets": 0}
```

#### `text` (required)
- **Type:** String
- **Length:** 3-200 characters (mode-specific recommendations below)
- **Special characters:** Use regular quotes, apostrophes are OK
- **Placeholders:** Use `%s` for player name insertion

**Length Recommendations by Mode:**

| Mode | Min | Ideal | Max | Example |
|------|-----|-------|-----|---------|
| Charades | 5 | 10-30 | 50 | `"Playing basketball"` |
| It Takes Tou | 20 | 40-80 | 150 | `"What's a childhood memory that still makes you smile?"` |
| Discussion | 10 | 20-40 | 60 | `"Best way to spend a rainy day"` |

**Valid:**
```json
"text": "What's your favorite childhood memory?"
"text": "Playing basketball"
"text": "Describe your perfect lazy Sunday"
```

**Invalid:**
```json
"text": ""                    // Too short
"text": "Hi"                  // Too short (< 3 chars)
"text": "What's your \"dream\"?" // Escape quotes or use single quotes
```

#### `numTargets` (required)
- **Type:** Integer
- **Range:** 0-5
- **Purpose:** Number of player names to interpolate into `text`
- **Must match:** Count of `%s` in `text`

**Examples:**

```json
// No interpolation
{"numTargets": 0, "text": "What's your favorite color?"}

// One player name
{"numTargets": 1, "text": "%s, tell us about your first crush"}

// Two player names
{"numTargets": 2, "text": "%s and %s, switch seats"}
```

**Validation Rule:**
```javascript
// Count of %s in text must equal numTargets
text.split("%s").length - 1 === numTargets
```

#### `secondary` (optional, required for virus)
- **Type:** String
- **Length:** 3-200 characters
- **Purpose:** Additional text for minigame/virus prompts
- **Required for:** `type: "virus"`
- **Optional for:** `type: "minigame"` or `type: "game"`

**Examples:**

```json
// Virus prompt (secondary required)
{
  "type": "virus",
  "text": "Everyone must speak in an accent",
  "secondary": "You can speak normally now",
  "numTargets": 0
}

// Minigame with secondary
{
  "type": "minigame",
  "text": "Stare into each other's eyes for 30 seconds",
  "secondary": "Time's up! How do you feel?",
  "numTargets": 0
}

// Normal prompt (no secondary needed)
{
  "type": "normal",
  "text": "What's your biggest fear?",
  "numTargets": 0
}
```

### Validation Rules

**File Level:**
1. ✓ Valid JSON syntax
2. ✓ UTF-8 encoding
3. ✓ `id` matches filename (without .json)
4. ✓ All required fields present

**Prompt Level:**
1. ✓ `numTargets` matches `%s` count in `text`
2. ✓ `type: "virus"` has `secondary` field
3. ✓ No duplicate `text` values
4. ✓ `text` length appropriate for mode
5. ✓ At least 25 prompts in array

**Kotlin Code Reference:**
```kotlin
// In DeckRepository.kt, prompts are deserialized as:
data class PromptJson(
    val type: String,
    val text: String,
    val numTargets: Int,
    val secondary: String? = null
)

// And converted to domain models:
sealed interface Prompt {
    val type: PromptType
    val numTargets: Int
}

data class NormalPrompt(val text: String, override val numTargets: Int): Prompt
data class MinigamePrompt(val text: String, override val numTargets: Int, val secondary: String?): Prompt
data class VirusPrompt(val text: String, override val numTargets: Int, val secondary: String): Prompt
// etc.
```

---

## 🏆 Trivia Deck Schema

### File Location
```
composeApp/src/commonMain/composeResources/files/decks/
└── toucan_trivia/*.json
```

### Schema Definition

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "required": ["id", "name", "description", "categories"],
  "properties": {
    "id": {
      "type": "string",
      "pattern": "^[a-z0-9_]+$"
    },
    "name": {
      "type": "string",
      "minLength": 1,
      "maxLength": 50
    },
    "description": {
      "type": "string",
      "minLength": 10,
      "maxLength": 100
    },
    "categories": {
      "type": "array",
      "minItems": 6,
      "maxItems": 6,
      "items": {
        "type": "object",
        "required": ["name", "questions"],
        "properties": {
          "name": {
            "type": "string",
            "minLength": 3,
            "maxLength": 30
          },
          "questions": {
            "type": "array",
            "minItems": 5,
            "maxItems": 5,
            "items": {
              "type": "object",
              "required": ["question", "answer", "points"],
              "properties": {
                "question": {
                  "type": "string",
                  "minLength": 10,
                  "maxLength": 200
                },
                "answer": {
                  "type": "string",
                  "minLength": 1,
                  "maxLength": 100
                },
                "points": {
                  "type": "integer",
                  "enum": [100, 200, 300, 400, 500]
                }
              }
            }
          }
        }
      }
    }
  }
}
```

### Complete Example

```json
{
  "id": "pop_culture",
  "name": "Pop Culture",
  "description": "Movies, music, celebrities, and trends",
  "categories": [
    {
      "name": "Movies",
      "questions": [
        {
          "question": "What movie features the line 'I'll be back'?",
          "answer": "The Terminator",
          "points": 100
        },
        {
          "question": "Who directed 'Pulp Fiction'?",
          "answer": "Quentin Tarantino",
          "points": 200
        },
        {
          "question": "What year was 'The Matrix' released?",
          "answer": "1999",
          "points": 300
        },
        {
          "question": "Which film won Best Picture at the 2020 Oscars?",
          "answer": "Parasite",
          "points": 400
        },
        {
          "question": "Who composed the score for 'Inception'?",
          "answer": "Hans Zimmer",
          "points": 500
        }
      ]
    },
    {
      "name": "Music",
      "questions": [
        {
          "question": "Who is known as the 'King of Pop'?",
          "answer": "Michael Jackson",
          "points": 100
        },
        {
          "question": "What band sang 'Bohemian Rhapsody'?",
          "answer": "Queen",
          "points": 200
        },
        {
          "question": "In what year did Woodstock take place?",
          "answer": "1969",
          "points": 300
        },
        {
          "question": "What is Beyoncé's fanbase called?",
          "answer": "Beyhive",
          "points": 400
        },
        {
          "question": "What was the first music video on MTV?",
          "answer": "Video Killed the Radio Star",
          "points": 500
        }
      ]
    },
    {
      "name": "TV Shows",
      "questions": [
        {"question": "...", "answer": "...", "points": 100},
        {"question": "...", "answer": "...", "points": 200},
        {"question": "...", "answer": "...", "points": 300},
        {"question": "...", "answer": "...", "points": 400},
        {"question": "...", "answer": "...", "points": 500}
      ]
    },
    {
      "name": "Celebrities",
      "questions": [
        {"question": "...", "answer": "...", "points": 100},
        {"question": "...", "answer": "...", "points": 200},
        {"question": "...", "answer": "...", "points": 300},
        {"question": "...", "answer": "...", "points": 400},
        {"question": "...", "answer": "...", "points": 500}
      ]
    },
    {
      "name": "Internet & Memes",
      "questions": [
        {"question": "...", "answer": "...", "points": 100},
        {"question": "...", "answer": "...", "points": 200},
        {"question": "...", "answer": "...", "points": 300},
        {"question": "...", "answer": "...", "points": 400},
        {"question": "...", "answer": "...", "points": 500}
      ]
    },
    {
      "name": "Fashion & Trends",
      "questions": [
        {"question": "...", "answer": "...", "points": 100},
        {"question": "...", "answer": "...", "points": 200},
        {"question": "...", "answer": "...", "points": 300},
        {"question": "...", "answer": "...", "points": 400},
        {"question": "...", "answer": "...", "points": 500}
      ]
    }
  ]
}
```

### Field Specifications

#### Deck Level

**`id`, `name`, `description`** - Same as Prompt Deck schema

**`categories`** (required)
- **Type:** Array of Category objects
- **Length:** Exactly 6 items (no more, no less)
- **Purpose:** Jeopardy-style board has 6 columns

### Category Object

#### `name` (required)
- **Type:** String
- **Length:** 3-30 characters
- **Purpose:** Category header displayed on trivia board

**Examples:**
```json
"name": "Geography"
"name": "History"
"name": "Science & Nature"
"name": "Pop Culture"
```

#### `questions` (required)
- **Type:** Array of Question objects
- **Length:** Exactly 5 items
- **Purpose:** One question per point value (100-500)

### Question Object

#### `question` (required)
- **Type:** String
- **Length:** 10-200 characters
- **Format:** Should end with `?` (question mark)
- **Purpose:** The trivia question displayed

**Examples:**
```json
"question": "What is the capital of France?"
"question": "Who painted the Mona Lisa?"
"question": "In what year did World War II end?"
```

#### `answer` (required)
- **Type:** String
- **Length:** 1-100 characters
- **Format:** Concise, specific answer
- **Capitalization:** Proper nouns capitalized

**Guidelines:**
- Include "The" if part of proper name: `"The Nile"` not `"Nile"`
- Full names: `"Leonardo da Vinci"` not `"Da Vinci"`
- Specific: `"France"` not `"A European country"`
- Numbers as digits: `"1969"` not `"Nineteen sixty-nine"`

**Examples:**
```json
"answer": "Paris"
"answer": "Leonardo da Vinci"
"answer": "1945"
"answer": "The Great Wall of China"
```

#### `points` (required)
- **Type:** Integer (enum)
- **Valid values:** `100`, `200`, `300`, `400`, or `500`
- **Order:** Must be in ascending order within `questions` array

**Structure:**
```json
"questions": [
  {"question": "Easy Q", "answer": "A", "points": 100},    // First (easiest)
  {"question": "Med-Easy Q", "answer": "A", "points": 200},
  {"question": "Medium Q", "answer": "A", "points": 300},
  {"question": "Med-Hard Q", "answer": "A", "points": 400},
  {"question": "Hard Q", "answer": "A", "points": 500}     // Last (hardest)
]
```

**Invalid:**
```json
{"points": 150}  // Not in enum
{"points": 500}  // First question (should be 100)
{"points": "100"}  // String instead of integer
```

### Validation Rules

**Deck Level:**
1. ✓ Exactly 6 categories
2. ✓ All required fields present
3. ✓ `id` matches filename

**Category Level:**
1. ✓ Exactly 5 questions per category
2. ✓ Category names are unique
3. ✓ `name` length 3-30 characters

**Question Level:**
1. ✓ Points are `[100, 200, 300, 400, 500]` in that order
2. ✓ No duplicate questions within deck
3. ✓ `question` ends with `?` (recommended)
4. ✓ `answer` is non-empty and specific

**Total Counts:**
- 6 categories × 5 questions = **30 total questions per deck**

**Kotlin Code Reference:**
```kotlin
// In DeckRepository.kt (TriviaRepository)
data class TriviaDeckJson(
    val id: String,
    val name: String,
    val description: String,
    val categories: List<TriviaCategoryJson>
)

data class TriviaCategoryJson(
    val name: String,
    val questions: List<TriviaQuestionJson>
)

data class TriviaQuestionJson(
    val question: String,
    val answer: String,
    val points: Int
)

// Converted to domain models:
data class TriviaDeck(...)
data class TriviaCategory(...)
data class TriviaQuestion(...)
```

---

## 🔧 JSON Validation Tools

### Online Validators

**Syntax:**
- [JSONLint](https://jsonlint.com/) - Check valid JSON
- [JSON Formatter](https://jsonformatter.curiousconcept.com/) - Format + validate

**Schema:**
- [JSON Schema Validator](https://www.jsonschemavalidator.net/) - Validate against schema

### Command Line

**Using `jq` (Mac/Linux):**
```bash
# Check valid JSON
jq empty your_deck.json

# Pretty print
jq . your_deck.json

# Count prompts
jq '.prompts | length' your_deck.json
```

**Using Python:**
```python
import json

# Validate syntax
with open('your_deck.json') as f:
    data = json.load(f)

# Check numTargets
for prompt in data['prompts']:
    count = prompt['text'].count('%s')
    assert count == prompt['numTargets'], f"Mismatch: {prompt['text']}"
```

### IDE Setup

**VS Code:**
1. Install "JSON" extension
2. Create `.vscode/settings.json`:
```json
{
  "json.schemas": [
    {
      "fileMatch": ["**/decks/it_takes_tou/*.json", "**/decks/toucan_charades/*.json"],
      "url": "./schemas/prompt-deck-schema.json"
    },
    {
      "fileMatch": ["**/decks/toucan_trivia/*.json"],
      "url": "./schemas/trivia-deck-schema.json"
    }
  ]
}
```

---

## 🚨 Common Errors

### Syntax Errors

**Missing comma:**
```json
{
  "id": "test"
  "name": "Test"  // ✗ Missing comma after "test"
}
```

**Trailing comma:**
```json
{
  "prompts": [
    {"text": "One", "type": "normal", "numTargets": 0},
    {"text": "Two", "type": "normal", "numTargets": 0},  // ✗ Trailing comma
  ]
}
```

**Unescaped quotes:**
```json
{"text": "What's your "favorite" thing?"}  // ✗ Quotes not escaped
{"text": "What's your 'favorite' thing?"}  // ✓ Use single quotes
```

### Schema Violations

**ID doesn't match filename:**
```
File: date_night.json
{
  "id": "datenight"  // ✗ Should be "date_night"
}
```

**numTargets mismatch:**
```json
{
  "numTargets": 2,
  "text": "%s, what's your favorite food?"  // ✗ Only one %s
}
```

**Missing secondary for virus:**
```json
{
  "type": "virus",
  "text": "Everyone must dance",
  "numTargets": 0
  // ✗ Missing "secondary" field
}
```

**Wrong points value:**
```json
{
  "question": "What is...?",
  "answer": "Answer",
  "points": 250  // ✗ Must be 100, 200, 300, 400, or 500
}
```

**Wrong category count:**
```json
{
  "categories": [
    {"name": "Cat1", "questions": [...]},
    {"name": "Cat2", "questions": [...]}
    // ✗ Only 2 categories, need exactly 6
  ]
}
```

---

## ✅ Quick Reference

### Prompt Deck Checklist

- [ ] File in correct folder for game mode
- [ ] Filename is `snake_case.json`
- [ ] `id` matches filename (without .json)
- [ ] `name` is Title Case
- [ ] `description` is 10-100 chars
- [ ] At least 25 `prompts`
- [ ] All prompts have `type`, `text`, `numTargets`
- [ ] `numTargets` matches `%s` count in `text`
- [ ] Virus prompts have `secondary`
- [ ] No duplicate prompts
- [ ] Valid JSON syntax

### Trivia Deck Checklist

- [ ] File in `toucan_trivia/` folder
- [ ] Filename is `snake_case.json`
- [ ] `id` matches filename
- [ ] Exactly 6 `categories`
- [ ] Each category has exactly 5 `questions`
- [ ] Points are [100, 200, 300, 400, 500] in order
- [ ] All questions end with `?`
- [ ] Answers are specific and clear
- [ ] No duplicate questions
- [ ] Valid JSON syntax

---

## 📖 Additional Resources

- **Deck Development Guide** - `deck-development-guide.md`
- **Content Guidelines** - `content-guidelines.md`
- **Collection System** - `collection-system.md`
- **JSON Spec** - [RFC 8259](https://tools.ietf.org/html/rfc8259)
- **JSON Schema** - [json-schema.org](https://json-schema.org/)

---

*Proper JSON structure ensures decks load correctly and users have a smooth experience!*
