# Deck Development Guide

Complete walkthrough for adding new decks to Toucan, from concept to production.

---

## 📋 Overview

This guide covers the full lifecycle of creating a new deck:
1. Planning and concept
2. Writing content
3. Creating JSON files
4. Registering in DeckRepository
5. Testing
6. Configuring premium/free status
7. Launching

---

## 🎯 Step 1: Planning Your Deck

### Choose Your Game Mode

First, determine which game mode your deck is for:

| Game Mode | Best For | Content Type |
|-----------|----------|--------------|
| **It Takes Tou** | Questions, conversations | Open-ended questions that spark dialogue |
| **Charades** | Acting, guessing | Nouns, actions, concepts to act out |
| **Discussion** | Debates, opinions | Topics with 3 prompts each |
| **Trivia** | Knowledge testing | Q&A with categories |

### Define Your Theme

- **Specific > Generic**: "Date Night Questions" > "General Questions"
- **Clear Audience**: Who is this deck for? (couples, friends, party)
- **Unique Value**: What makes this deck different from existing ones?

### Plan Your Content Size

| Game Mode | Minimum | Recommended | Maximum |
|-----------|---------|-------------|---------|
| It Takes Tou | 40 | 50-60 | 100 |
| Charades | 50 | 100-200 | 300 |
| Discussion | 30 | 40-50 | 60 |
| Trivia | 30 (fixed) | 30 | 30 |

**Why more is better:**
- Reduces repetition in multiple playthroughs
- Allows for variety and difficulty balance
- Increases perceived value for premium decks

---

## ✍️ Step 2: Writing Content

### For Prompt-Based Decks (It Takes Tou, Charades)

**Best Practices:**

1. **Clarity First**
   ```json
   ✓ Good: "What's your favorite childhood memory?"
   ✗ Bad: "Think about when you were young - what memory stands out as particularly meaningful or nostalgic to you?"
   ```

2. **Appropriate Length**
   - Charades: 2-6 words ("Playing basketball", "Eating spaghetti")
   - It Takes Tou: Full sentences, 5-15 words
   - Discussion: 3-10 words per topic

3. **Variety in Difficulty**
   ```json
   Easy:   "Brushing your teeth"
   Medium: "Robot dancing"
   Hard:   "Conducting an orchestra"
   ```

4. **Balance Tone**
   - Mix lighthearted and serious (for It Takes Tou)
   - Mix simple and challenging (for Charades)
   - Mix silly and thought-provoking (for Discussion)

### For Trivia Decks

**Structure:**
- 6 categories per deck
- 5 questions per category (100, 200, 300, 400, 500 points)
- Total: 30 questions

**Writing Good Questions:**

```json
✓ Good: "What is the capital of Australia?"
  - Clear, specific, one answer
  - Answer: "Canberra"

✗ Bad: "What's the main city in Australia?"
  - Ambiguous (Sydney vs Canberra)
```

**Difficulty Progression:**
- 100pts: Common knowledge everyone should know
- 200pts: Most people might know
- 300pts: Requires some knowledge
- 400pts: Harder, but not obscure
- 500pts: Challenging but fair

---

## 📝 Step 3: Creating JSON Files

### File Location

Place your JSON file in the appropriate folder:

```
composeApp/src/commonMain/composeResources/files/decks/
├── it_takes_tou/
│   └── your_deck_id.json          ← Add here for It Takes Tou
├── toucan_charades/
│   └── your_deck_id.json          ← Add here for Charades
├── toucan_discuss/
│   └── your_deck_id.json          ← Add here for Discussion
└── toucan_trivia/
    └── your_deck_id.json          ← Add here for Trivia
```

### Naming Convention

**File name:** `snake_case_id.json`

Examples:
- ✓ `date_night.json`
- ✓ `friendship_check_in.json`
- ✓ `pop_culture.json`
- ✗ `Date Night.json` (no spaces)
- ✗ `dateNight.json` (no camelCase)

### JSON Format: Prompt Deck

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
    }
  ]
}
```

**Field Breakdown:**
- `id`: Unique identifier (must match filename without .json)
- `name`: Display name shown in UI (Title Case)
- `description`: Brief description (shown in deck selection)
- `prompts`: Array of prompt objects

**Prompt Fields:**
- `type`: Prompt type (see below)
- `numTargets`: How many player names to interpolate (0 = none)
- `text`: The actual prompt
- `secondary` (optional): For virus/minigame prompts

**Prompt Types:**

| Type | Use For | Requires Secondary |
|------|---------|-------------------|
| `normal` | Standard prompts | No |
| `minigame` | Special game within game | Optional |
| `virus` | Ongoing effects | Yes (cure text) |
| `bottoms up` | Drinking prompts | No |
| `punishment` | Penalty actions | No |
| `spicy` | Adult content | No |

### JSON Format: Trivia Deck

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
    }
  ]
}
```

**Must Have:**
- Exactly 6 categories
- Exactly 5 questions per category
- Points must be [100, 200, 300, 400, 500] in that order

---

## 🔧 Step 4: Register in DeckRepository

**File:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/data/DeckRepository.kt`

### Option A: Add to Existing Collection

Find the appropriate collection and add your deck to its `decks` list:

```kotlin
DeckCollection(
    id = "itt_couples",
    name = "Couples",
    description = "Romantic conversations for partners",
    decks = listOf(
        DeckInfo("date_night", "Date Night", "Playful questions", 55),
        DeckInfo("relationship_check_in", "Relationship Check-In", "Healthy communication", 50),
        DeckInfo("spicy", "Spicy", "Intimate questions (18+)", 50),
        DeckInfo("your_new_deck", "Your New Deck", "Description", 50)  // ← Add here
    ),
    icon = Res.drawable.chalice
)
```

**DeckInfo Parameters:**
1. `id` - Deck ID (must match JSON filename)
2. `name` - Display name (must match JSON name)
3. `description` - Brief description
4. `promptCount` - Total number of prompts/questions

### Option B: Create New Collection

Add a new collection to the appropriate list:

```kotlin
private val itTakesTouCollections = listOf(
    // ... existing collections ...

    // Your new collection
    DeckCollection(
        id = "itt_your_collection",
        name = "Your Collection Name",
        description = "What this collection is about",
        decks = listOf(
            DeckInfo("deck_one", "Deck One", "Description", 50),
            DeckInfo("deck_two", "Deck Two", "Description", 50)
        ),
        isFree = false,  // Premium by default
        icon = Res.drawable.chalice,
        visibleInMenu = true  // Show in deck selection
    )
)
```

**Collection Fields:**
- `id`: Unique collection identifier (itt_*, charades_*, etc.)
- `name`: Display name in UI
- `description`: What the collection contains
- `decks`: List of DeckInfo objects
- `isFree`: `true` for free, `false` for premium (default)
- `icon`: Drawable resource (shield, chalice, beer, cocktail, fire_water)
- `visibleInMenu`: `true` to show, `false` to hide (default: true)

### Icon Options

```kotlin
Res.drawable.shield      // Free/Essentials
Res.drawable.chalice     // General premium
Res.drawable.beer        // Party/Social
Res.drawable.cocktail    // Premium/Fancy
Res.drawable.fire_water  // Spicy/Wild
```

---

## 🧪 Step 5: Testing Your Deck

### Pre-Launch Checklist

- [ ] **JSON Validation**
  - Valid JSON syntax (use JSON validator)
  - All required fields present
  - ID matches filename
  - Prompt count is accurate

- [ ] **Load Test**
  - Build and run app
  - Navigate to your deck
  - Verify it loads without errors
  - Check no crash on selection

- [ ] **Content Test**
  - Play through 10-15 prompts
  - Verify text displays correctly
  - Check for typos
  - Test on both iOS and Android
  - Verify text fits on screen (not cut off)

- [ ] **Edge Cases**
  - Test first prompt
  - Test last prompt
  - Test with minimum players
  - Test with maximum players
  - Test special characters (', ", ?, !)

### Dev Mode Testing

**Enable Dev Mode:**
1. Go to Settings
2. Tap Toucan logo 7 times
3. Developer Settings appear

**Useful Dev Controls:**
- **Force Unlock Premium** - Test premium decks without purchase
- **Force Lock Premium** - Test free user experience
- **Unlock All Collections** - Quick access to all content
- **Reset All Unlocks** - Return to fresh state

### Testing Premium/Free Status

1. **Lock Premium** using dev mode
2. Verify deck shows lock icon (if premium)
3. Tap locked deck → purchase dialog should appear
4. **Unlock Premium** using dev mode
5. Verify deck becomes accessible

---

## 💎 Step 6: Configure Premium/Free Status

### Making a Deck Free

```kotlin
DeckCollection(
    id = "collection_id",
    name = "Collection Name",
    description = "Description",
    decks = listOf(/* ... */),
    isFree = true,  // ← Set this
    icon = Res.drawable.shield  // Use shield icon for free
)
```

**Free Decks Should:**
- Showcase the game mode
- Be high quality (users try these first)
- Cover broad appeal topics
- Total ~40% of content per mode

### Making a Deck Premium

```kotlin
DeckCollection(
    id = "collection_id",
    name = "Collection Name",
    description = "Description",
    decks = listOf(/* ... */),
    isFree = false,  // ← Default (can omit)
    icon = Res.drawable.chalice
)
```

**Premium Decks Should:**
- Offer specialized/niche content
- Be high quality and well-tested
- Provide clear value over free decks
- Total ~60% of content per mode

### Collection ID for Unlocks

When users unlock premium, collection IDs are checked:

```kotlin
// In UnlockRepository.kt
private val ALL_COLLECTION_IDS = setOf(
    // Add your collection ID here if it's premium
    "itt_couples",
    "itt_growth",
    "charades_pop_culture",
    "charades_themed",
    "your_new_collection"  // ← Add here
)
```

---

## 🚀 Step 7: Launch Checklist

### Pre-Launch

- [ ] JSON validated and tested
- [ ] Registered in DeckRepository
- [ ] Tested in dev mode
- [ ] Tested as free user
- [ ] Tested as premium user
- [ ] Verified on iOS
- [ ] Verified on Android
- [ ] No typos or errors
- [ ] Text displays correctly
- [ ] Icon looks good
- [ ] Description is clear

### Post-Launch Monitoring

- [ ] Check for crash reports
- [ ] Monitor user feedback
- [ ] Track play count (if analytics enabled)
- [ ] Note which prompts are skipped often
- [ ] Gather feedback from users

### Iteration

Based on feedback:
- Add more prompts to successful decks
- Remove or replace prompts that don't land
- Create related decks for popular themes
- Balance difficulty based on skip rate

---

## 📚 Examples: Full Workflow

### Example 1: Adding "Movie Night" Charades Deck

**1. Planning**
- Game Mode: Toucan Charades
- Theme: Movie Night (movie titles and characters)
- Target: 150 prompts
- Audience: Movie fans, party setting

**2. Writing Content**
```
Forrest Gump
Harry Potter
The Godfather
... (147 more)
```

**3. Create JSON**
File: `composeApp/src/commonMain/composeResources/files/decks/toucan_charades/movie_night.json`

```json
{
  "id": "movie_night",
  "name": "Movie Night",
  "description": "Classic and modern films to act out",
  "prompts": [
    {"type": "normal", "numTargets": 0, "text": "Forrest Gump"},
    {"type": "normal", "numTargets": 0, "text": "Harry Potter"}
  ]
}
```

**4. Register**
In `DeckRepository.kt`:

```kotlin
DeckCollection(
    id = "charades_pop_culture",
    name = "Pop Culture",
    description = "Celebrity impressions and trendy references",
    decks = listOf(
        DeckInfo("celebrities", "Celebrities", "Famous people", 100),
        DeckInfo("movies", "Movies", "Popular films", 100),
        DeckInfo("movie_night", "Movie Night", "Classic and modern films", 150)  // ← Add
    ),
    icon = Res.drawable.cocktail
)
```

**5. Test**
- Build app
- Navigate to Charades → Pop Culture
- Play "Movie Night" deck
- Verify 150 prompts load correctly

**6. Launch**
- Commit to repository
- Include in next app update

### Example 2: Creating New "Travel Dreams" It Takes Tou Collection

**1. Planning**
- Game Mode: It Takes Tou
- Theme: Travel and adventure
- 3 decks: Bucket List (50), Travel Stories (50), Dream Destinations (50)
- Audience: Friends, couples

**2-3. Write Content & Create JSONs**

Create three files:
- `bucket_list.json`
- `travel_stories.json`
- `dream_destinations.json`

**4. Register New Collection**

```kotlin
private val itTakesTouCollections = listOf(
    // ... existing collections ...

    DeckCollection(
        id = "itt_travel",
        name = "Travel Dreams",
        description = "Explore the world through conversation",
        decks = listOf(
            DeckInfo("bucket_list", "Bucket List", "Places you must visit", 50),
            DeckInfo("travel_stories", "Travel Stories", "Adventures you've had", 50),
            DeckInfo("dream_destinations", "Dream Destinations", "Where you'd go next", 50)
        ),
        isFree = false,  // Premium collection
        icon = Res.drawable.chalice
    )
)
```

**5. Test All Three Decks**

**6. Launch as Premium Collection**

---

## ⚠️ Common Mistakes

### ❌ ID Mismatch
```json
// Filename: date_night.json
{
  "id": "datenight",  // ✗ Doesn't match filename
  ...
}
```
Should be `"id": "date_night"`

### ❌ Wrong numTargets
```json
{"type": "normal", "numTargets": 1, "text": "What's your favorite color?"}
```
No `%s` in text, so should be `numTargets: 0`

### ❌ Forgot to Register
Created JSON but didn't add to DeckRepository → deck won't appear in app

### ❌ Wrong Folder
Put It Takes Tou deck in charades folder → won't load

### ❌ Typo in Deck ID
```kotlin
DeckInfo("date_nite", ...)  // ✗ File is date_night.json
```

### ❌ Inaccurate Prompt Count
```kotlin
DeckInfo("date_night", "Date Night", "...", 50)  // ✗ Actually has 55 prompts
```
Doesn't break app, but misleads users

---

## 💡 Pro Tips

1. **Batch Create**: Write all content in a spreadsheet first, then convert to JSON
2. **Test Early**: Create JSON with 5-10 prompts first, test loading, then add rest
3. **Use Templates**: Copy existing deck JSON as starting point
4. **Version Control**: Commit after each deck for easy rollback
5. **Get Feedback**: Test with friends before launch
6. **Monitor Analytics**: Track which decks are most popular (if enabled)
7. **Iterate**: Add prompts to successful decks over time

---

## 📞 Next Steps

After reading this guide:

1. **Plan Your Deck** - Use Step 1 as a worksheet
2. **Review Content Guidelines** - Read `content-guidelines.md` for writing tips
3. **Check JSON Schemas** - Reference `deck-json-schemas.md` for exact formats
4. **Understand Collections** - Read `collection-system.md` for premium/free logic

**Ready to create?** Start with a small deck (25-30 prompts) to get familiar with the workflow, then scale up!

---

*Questions or issues? Check the troubleshooting section in `content-guidelines.md` or review existing decks in the codebase for examples.*
