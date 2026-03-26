# Content Expansion Guide

## Act Tou (Charades) Deck Expansion

### Current Status

All Act Tou decks currently have **~100 prompts each**. To reduce repeats during gameplay and improve user experience, we need to expand these to **200 prompts per deck**.

**Improved Shuffle Logic:** The game now continues through the deck sequentially and only reshuffles when 75% of prompts have been used. This means 200 prompts will support 15+ rounds before users see repeats.

### Deck Expansion Plan

| Deck | Current | Target | Needed |
|------|---------|--------|--------|
| Movies | 100 | 200 | +100 |
| Celebrities | 100 | 200 | +100 |
| Actions | 100 | 200 | +100 |
| Animals | 99 | 200 | +101 |
| Food | 100 | 200 | +100 |
| Girls Night | 100 | 200 | +100 |

**Total prompts needed:** ~600

### Prompt Creation Guidelines

#### Format
```json
{ "type": "normal", "numTargets": 0, "text": "Prompt Text" }
```

#### General Rules
- **Keep it simple** - One or two words is ideal for charades
- **Make it recognizable** - Players need to be able to act it out and guess it
- **Avoid obscure references** - Stick to well-known items
- **Consider difficulty** - Mix easy, medium, and hard prompts
- **No duplicates** - Check existing prompts before adding

#### Deck-Specific Guidelines

**Movies:**
- Popular films from 1970s-2020s
- Mix genres: action, comedy, romance, horror, animation
- Include both classics and recent hits
- Consider iconic scenes that are easy to act out
- Examples: "The Lion King", "Frozen", "Titanic", "Jurassic Park"

**Celebrities:**
- Actors, musicians, athletes, influencers
- Focus on people with distinctive mannerisms or looks
- Include current and classic celebrities
- Mix professions (actors, singers, athletes, politicians)
- Examples: "Beyoncé", "The Rock", "Oprah", "Michael Jackson"

**Actions:**
- Verbs and activities
- Mix everyday actions with silly/dramatic ones
- Include sports movements, dance moves, daily activities
- Make them visually distinct
- Examples: "Surfing", "Brushing teeth", "Doing yoga", "Taking a selfie"

**Animals:**
- Common and exotic animals
- Focus on animals with distinctive movements
- Include pets, farm animals, wild animals, insects
- Consider sounds and behaviors
- Examples: "Penguin", "Kangaroo", "Elephant", "Sloth"

**Food:**
- Popular dishes, snacks, beverages
- Include foods with distinctive preparation or eating methods
- Mix cuisines and food types
- Consider iconic foods that are easy to mime
- Examples: "Pizza", "Sushi", "Ice cream cone", "Spaghetti"

**Girls Night:**
- Beauty/self-care activities
- Social activities
- Fashion and style items
- Pop culture references geared toward women
- Examples: "Getting a manicure", "Putting on mascara", "Wine tasting", "Taking off high heels"

### Premium Decks (Future)

For premium/paid decks, target **300-400 prompts** to provide exceptional value. Premium decks can include:
- More niche/specialized content
- Themed collections (e.g., "90s Nostalgia", "Anime Characters")
- Holiday-specific content
- Adult/mature themes (properly labeled)

### How to Add Prompts

1. Open the deck JSON file in `composeApp/src/commonMain/composeResources/files/decks/toucan_charades/`
2. Add prompts to the `prompts` array
3. Maintain alphabetical order within categories (optional but helpful)
4. Test the deck in-app after adding
5. Verify no duplicates exist

### Styling Requirements

#### Act Tou (Charades) Decks

Each Act Tou deck requires a unique **CharadesTheme** configuration in `ToucanTheme.kt`:

**Location:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/ui/theme/ToucanTheme.kt`

**Format:**
```kotlin
"deck_id" -> CharadesTheme(
    gradientColors = listOf(
        Color(0xFFHEXCODE), // Dark shade
        Color(0xFFHEXCODE), // Medium shade
        Color(0xFFHEXCODE)  // Light shade
    ),
    textColor = Color.White // or Color(0xFF1A1A1A) for dark text
)
```

**Design Principles:**
- **High contrast gradients** for readability when phone is on forehead
- 3-color gradient (dark → medium → light)
- Text color must be highly readable against ALL gradient colors
- Each deck should have a visually distinct color scheme
- Test in actual gameplay with phone on forehead

**Existing Themes:**
| Deck ID | Gradient Colors | Text Color | Theme |
|---------|-----------------|------------|-------|
| movies | Dark red → Firebrick → Indian red | Gold (#FFD700) | Hollywood glamour |
| celebrities | Deep purple → Purple → Light purple | White | Star power |
| actions | Deep orange → Orange → Light orange | Black | Energy/movement |
| animals | Dark green → Green → Light green | White | Nature |
| food | Amber → Yellow → Light yellow | Dark brown | Appetizing |
| girls_night | Pink → Hot pink → Light pink | White | Feminine/fun |

**Adding a New Act Tou Deck:**
1. Create deck JSON file in `composeApp/src/commonMain/composeResources/files/decks/toucan_charades/`
2. Add CharadesTheme to `getCharadesTheme()` function in `ToucanTheme.kt`
3. Test readability in landscape orientation with phone on forehead
4. Ensure gradient flows nicely and text is always readable

#### It Takes Tou Decks

It Takes Tou collections use **custom animated backgrounds** mapped to PromptTypes.

**Location:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/ui/components/PromptBackgrounds.kt`

**Available Animations:**
| PromptType | Animation | Description | Use Case |
|------------|-----------|-------------|----------|
| Normal | Flowing waves | Ambient, calm shimmer | Standard questions |
| Minigame | Synthwave grid | Retro neon aesthetic | Fun/playful prompts |
| Virus | Jelly blobs | Playful organic motion | Growth & reflection questions |
| BottomsUp | Rising bubbles | Champagne celebration | Achievement/positive prompts |
| Punishment | VHS glitch | Dark, edgy aesthetic | Challenging/difficult prompts |
| Spicy | Flame particles | Heat and intensity | Intimate/provocative questions |

**How Collections Use Animations:**

Each It Takes Tou collection can be assigned a specific background animation to match its theme. For example:
- "Growth & Reflection" collection uses `VirusBackground` (per code comment line 270 in PromptBackgrounds.kt)
- "Heart to Heart" might use `SpicyBackground` for intimate questions
- "Getting Closer" might use `NormalBackground` for gentle conversation starters

**Adding a New It Takes Tou Collection:**
1. Create collection JSON files in `composeApp/src/commonMain/composeResources/files/decks/it_takes_tou/`
2. Determine which PromptType/animation best fits the collection's emotional tone
3. Consider creating a new background animation if none fit (requires Compose Canvas expertise)
4. Document which animation is used for which collection

**Creating New Background Animations:**

If you need a new animation style:
1. Add new PromptType to `domain/models/Prompt.kt`
2. Create background composable in `PromptBackgrounds.kt` following existing patterns
3. Add color scheme to `PromptColors` object in `ToucanTheme.kt`
4. Update `AnimatedPromptBackground` to include new type
5. Update `getPromptTypeColors()` function

**Design Principles for Backgrounds:**
- Animations should be subtle and not distract from text
- Use `rememberInfiniteTransition` for smooth, continuous animations
- Keep frame rate high (avoid heavy computations in Canvas)
- Ensure text remains readable at all times
- Match emotional tone of content (calm, playful, intense, etc.)

### Testing Checklist

After adding prompts:
- [ ] All prompts follow the JSON format correctly
- [ ] No duplicate prompts within the deck
- [ ] Prompts are appropriate for the deck theme
- [ ] Mix of difficulty levels
- [ ] Deck loads without errors in the app
- [ ] New prompts appear during gameplay

**Additional checks for styled decks:**
- [ ] **Act Tou:** CharadesTheme added to `getCharadesTheme()` in ToucanTheme.kt
- [ ] **Act Tou:** Text is readable against all gradient colors
- [ ] **Act Tou:** Theme tested in landscape on physical device with phone on forehead
- [ ] **It Takes Tou:** Collection assigned appropriate PromptType/background animation
- [ ] **It Takes Tou:** Animation tone matches collection's emotional content

### Priority Order

1. **Movies** - Most universally recognized content
2. **Celebrities** - High engagement, but requires cultural knowledge
3. **Actions** - Easy to expand, universally playable
4. **Animals** - Easy to expand, universally playable
5. **Food** - Moderate difficulty to expand
6. **Girls Night** - More specific audience, requires thoughtful expansion

---

## Other Game Mode Content Expansion

### Toucan Drink, It Takes Tou, Toucan Discuss

These modes also benefit from larger decks. Follow similar principles:
- 200 prompts for free decks
- 300-400 for premium decks
- Maintain deck theme and tone
- Balance difficulty and appropriateness

### Toucan Trivia

Trivia decks have a fixed structure:
- 6 categories
- 5 questions per category (100, 200, 300, 400, 500 points)
- 30 questions total per deck

To expand trivia, create new complete deck files with fresh categories.
