# Content Guidelines

Best practices for writing engaging, appropriate, and high-quality content for Toucan decks.

---

## 🎯 Core Principles

### 1. Clarity Over Cleverness
Users should instantly understand what to do/say. Avoid ambiguity.

```
✓ Good: "Your most embarrassing moment"
✗ Bad: "That time you wish you could forget but can't"
```

### 2. Brevity is Beautiful
Mobile screens are small. Keep text concise and scannable.

```
✓ Good: "What's your biggest fear?"
✗ Bad: "If you had to choose one thing that scares you more than anything else in the world, what would it be?"
```

### 3. Universal > Niche
Unless creating a specialized deck, avoid references only some will understand.

```
✓ Good: "Playing basketball"
✗ Bad: "Performing a Eurostep layup" (too specific for general charades)
```

### 4. Energy Balance
Mix high-energy and calm prompts. Not everything needs to be extreme.

```
Good deck progression:
- "Taking a selfie" (easy, calm)
- "Break dancing" (medium, energetic)
- "Job interview" (easy, calm)
- "Keg stand" (hard, wild)
```

---

## 📝 Writing for Each Game Mode

### It Takes Tou (Conversation Prompts)

**Purpose:** Spark meaningful conversations between 2 players.

**Characteristics:**
- Full sentences (questions or prompts)
- 5-15 words ideal
- Open-ended (no yes/no unless followed by "why?")
- Personal but not invasive
- Thought-provoking

**Good Examples:**

```json
{"text": "What's a childhood memory that still makes you smile?"}
{"text": "If you could relive one day, which would you choose?"}
{"text": "What's something you've always wanted to learn?"}
{"text": "Describe your perfect lazy Sunday"}
```

**What to Avoid:**

```json
✗ "Do you like pizza?" (too simple, yes/no)
✗ "What is your Social Security number?" (invasive)
✗ "Explain the socioeconomic implications of..." (too academic)
✗ "Tell me everything about your childhood" (too broad)
```

**Tone Levels:**

| Level | Example | Best For |
|-------|---------|----------|
| **Light** | "What's your go-to karaoke song?" | Getting Started, Friends |
| **Medium** | "What's a lesson you learned the hard way?" | Deep Dive, Growth |
| **Deep** | "What do you wish you could tell your younger self?" | Heart to Heart, Couples |
| **Spicy** | "What's your biggest turn-on?" | Spicy deck (18+) |

### Toucan Charades (Acting Prompts)

**Purpose:** Give one player something to act out while others guess.

**Characteristics:**
- 2-6 words max
- Nouns, verbs, or short phrases
- Physically actable
- Recognizable concept
- No talking/sounds allowed during acting

**Good Examples:**

```json
{"text": "Brushing your teeth"}
{"text": "Swimming"}
{"text": "The Titanic"}
{"text": "Drunk texting"}
```

**What to Avoid:**

```json
✗ "The concept of democracy" (abstract)
✗ "Photosynthesis at the molecular level" (too complex)
✗ "This specific scene from that one movie" (too specific)
✗ "Purple" (just a color, hard to act)
```

**Difficulty Progression:**

| Difficulty | Characteristics | Examples |
|------------|-----------------|----------|
| **Easy** | Common activities, universal | "Eating", "Sleeping", "Walking a dog" |
| **Medium** | Specific actions, pop culture | "Moonwalking", "Zombie walking", "Singing karaoke" |
| **Hard** | Abstract concepts, specific scenarios | "Job interview", "Failing a sobriety test", "Quantum physics" |

**Categories That Work Well:**
- Actions (everyday activities)
- Animals (easy to act out)
- Movies/TV (pop culture)
- Celebrities (impressions)
- Food (eating actions)
- Sports (activities)
- Occupations (mime the job)
- Emotions (facial expressions)

### Toucan Discuss (Discussion Topics)

**Purpose:** Provide 3 topics for group to discuss and vote on.

**Characteristics:**
- 3-8 words
- Debatable or conversational
- Not yes/no (needs discussion)
- Group-appropriate

**Good Examples:**

```json
{"text": "Pineapple on pizza"}
{"text": "Best decade for music"}
{"text": "Time travel: past or future?"}
{"text": "Cats vs dogs"}
```

**What to Avoid:**

```json
✗ "Murder" (too dark for party game)
✗ "Is water wet?" (overdone meme)
✗ "Detailed political policy discussion" (too divisive/complex)
```

### Toucan Trivia (Question & Answer)

**Purpose:** Test knowledge in Jeopardy-style format.

**Characteristics:**
- Clear, unambiguous question
- One correct answer (with possible variations)
- Fact-based, not opinion
- Appropriately difficult for point value

**Good Examples:**

```json
{
  "question": "What is the capital of Australia?",
  "answer": "Canberra",
  "points": 100
}

{
  "question": "Which artist painted the Sistine Chapel ceiling?",
  "answer": "Michelangelo",
  "points": 300
}
```

**What to Avoid:**

```json
✗ {
    "question": "What's the best movie?",
    "answer": "The Godfather"
  }
  // Opinion-based

✗ {
    "question": "What city has kangaroos?",
    "answer": "Sydney"
  }
  // Multiple correct answers (ambiguous)

✗ {
    "question": "In what year did the Battle of Hastings occur, considering the Julian calendar discrepancies?",
    "answer": "1066"
  }
  // Overly complex for trivia
```

**Answer Format:**
- Include "The" if part of name: "The Nile" not "Nile"
- Full names for people: "Leonardo da Vinci" not "Da Vinci"
- Accept variations in parentheses (for host to judge)
- Be specific: "France" not "Europe"

---

## 🎨 Tone & Appropriateness

### Content Ratings

| Rating | Description | Mark As | Example Decks |
|--------|-------------|---------|---------------|
| **Family** | All ages, no innuendo | `normal` type | Getting Started, Essentials |
| **PG-13** | Mild adult themes, no explicit | `normal` type | Bar Night, Hot Takes |
| **Mature** | Adult themes, innuendo OK | `normal` type | Bro Down, Friends Groups |
| **18+** | Explicit, sexual content | `spicy` type | Spicy (couples) |

### Writing for Different Audiences

**Friends (PG-13):**
```json
✓ "Most embarrassing drunk story"
✓ "Worst date you've been on"
✗ "Detailed sexual history" (too intimate for friends)
```

**Couples (Can be Spicy):**
```json
✓ "What first attracted you to me?"
✓ "Favorite memory of us together"
✓ "What's your biggest turn-on?" (if spicy deck)
✗ "What's your partner's biggest flaw?" (creates conflict)
```

**Family (G Rated):**
```json
✓ "Favorite family tradition"
✓ "Best vacation memory"
✗ "Ever lied to your parents?" (awkward at family dinner)
```

### Humor Guidelines

**Good Humor:**
- Self-deprecating options
- Silly scenarios
- Light embarrassment
- Pop culture references

```json
{"text": "Drunk texting your ex"}
{"text": "Trying to look cool and failing"}
{"text": "Brain freeze"}
```

**Avoid:**
- Mean-spirited prompts
- Punching down humor
- Political divisiveness
- Gross-out for shock value

---

## 🌍 Inclusivity & Accessibility

### Be Culturally Aware

**Avoid:**
- Assumptions about religion, family structure, relationships
- US-centric references (unless clearly a US culture deck)
- Stereotypes
- Offensive slang or outdated terms

**Good:**
```json
✓ "Favorite holiday tradition" (open to all holidays)
✓ "Biggest influence in your life" (not assuming parents)
✓ "Comfort food" (not assuming cuisine)
```

**Less Good:**
```json
✗ "What did you get for Christmas?" (assumes celebration)
✗ "What does your mom think?" (assumes alive/present)
✗ "Beer pong" (assumes drinking culture, though OK in drinking game)
```

### Physical Accessibility (Charades)

Most charades prompts work for various abilities, but be mindful:

```json
✓ "Using a phone" (universal gesture)
✓ "Eating" (universal gesture)
Caution: "Running a marathon" (not everyone can run)
Better: "Finishing a race" (can be acted many ways)
```

### Language Clarity

- Use common vocabulary
- Avoid idioms that don't translate
- Be clear with pronouns
- Define technical terms if needed

---

## 📏 Length & Formatting Guidelines

### Character Limits

| Game Mode | Min | Ideal | Max | Reasoning |
|-----------|-----|-------|-----|-----------|
| It Takes Tou | 20 | 40-80 | 150 | Full sentences, readable |
| Charades | 5 | 10-30 | 50 | Quick glance while on forehead |
| Discussion | 10 | 20-40 | 60 | Group needs to scan 3 at once |
| Trivia Q | 20 | 40-80 | 150 | Clear question |
| Trivia A | 3 | 5-20 | 40 | Quick answer |

### Special Characters

**Safe to use:**
- Apostrophes: `"What's your favorite..."`
- Question marks: `"Where would you travel?"`
- Commas: `"Dance, sing, or act?"`
- Ampersands: `"Mom & Dad"`
- Numbers: `"Top 3 movies"`

**Escape in JSON:**
- Quotes within text: `"What's your \"dream job\"?"` → Use single quotes instead: `"What's your 'dream job'?"`
- Newlines: Avoid (use spaces instead)

**Avoid:**
- Emojis (may not render on all devices)
- Unicode symbols (★, ♥, etc.) - may not render
- HTML tags
- Markdown formatting

### Capitalization

**It Takes Tou & Discussion:**
- Sentence case: `"What's your favorite color?"`
- Capitalize proper nouns: `"Have you been to Paris?"`

**Charades:**
- Title Case for names: `"The Godfather"`
- Sentence case for actions: `"Brushing your teeth"`

---

## 🔍 Quality Assurance

### Self-Review Checklist

Before submitting prompts:

**Clarity:**
- [ ] Can I understand this in 2 seconds?
- [ ] Is there only one interpretation?
- [ ] Would my grandma understand this?

**Appropriateness:**
- [ ] Matches the deck's target audience?
- [ ] No offensive content (unless marked spicy)?
- [ ] Inclusive and respectful?

**Engagement:**
- [ ] Would I want to answer/act this?
- [ ] Does it spark conversation/action?
- [ ] Is it fun or thought-provoking?

**Technical:**
- [ ] Proper spelling and grammar?
- [ ] Within character limits?
- [ ] No special formatting issues?

### Common Issues

| Issue | Example | Fix |
|-------|---------|-----|
| **Too vague** | "That thing" | Be specific: "Your biggest fear" |
| **Too long** | 3 sentences | Combine to 1 sentence |
| **Too personal** | "Deepest regret" in friends deck | Move to couples/deep deck |
| **Too obscure** | Niche reference | Broaden or move to themed deck |
| **Typo** | "Whats you're favorit" | Proofread! |

---

## 🎯 Prompt Interpolation (Advanced)

Some game modes support player name insertion using `%s` placeholders.

### When to Use

**Currently:** ToucanDrink mode (hidden)
**Future:** Potentially other modes

### How It Works

```json
{
  "type": "normal",
  "numTargets": 2,
  "text": "%s, kiss %s or drink 2 times"
}
```

Game engine replaces `%s` with random player names:
→ "Alice, kiss Bob or drink 2 times"

### Rules

1. **numTargets must match %s count:**
   ```json
   ✓ {"numTargets": 2, "text": "%s and %s go head to head"}
   ✗ {"numTargets": 1, "text": "%s and %s go head to head"} // Mismatch!
   ```

2. **Use `numTargets: 0` for no interpolation:**
   ```json
   ✓ {"numTargets": 0, "text": "Everyone drinks!"}
   ```

3. **Player count matters:**
   - Game mode enforces minimum players
   - Don't create `numTargets: 5` if mode allows 2 players

---

## 📊 Deck Composition Strategy

### Variety is Key

**Don't:**
- 50 prompts all about food
- All easy or all hard
- All silly or all serious

**Do:**
- Mix topics within theme
- Balance difficulty
- Vary tone (funny → thoughtful → funny)

### Example: "Date Night" Deck Composition

```
Topics:
- 30% First impressions / attraction
- 25% Shared experiences
- 20% Future dreams
- 15% Playful / flirty
- 10% Deeper reflection

Tone:
- 40% Lighthearted
- 40% Romantic
- 20% Thoughtful

Difficulty:
- 30% Easy (comfortable)
- 50% Medium (engaging)
- 20% Deep (vulnerable)
```

### Pacing

Arrange prompts to flow well:
1. Start with easy/fun (warm up)
2. Build to medium depth
3. Sprinkle in deep ones
4. End on positive note

**Random shuffle note:** Game engine randomizes, so don't rely on order. Just ensure variety throughout.

---

## 🚫 What to Avoid

### Content to Exclude

**Never Include:**
- Illegal activities
- Self-harm references
- Explicit violence
- Hate speech or slurs
- Non-consensual scenarios
- Anything targeting minors inappropriately

**Be Careful With:**
- Political topics (very divisive)
- Religion (personal beliefs)
- Trauma (can trigger)
- Money (creates awkwardness)
- Weight/appearance (sensitive)

### Prompt Structures to Avoid

**Too Open:**
```json
✗ "Say something" // No direction
```

**Multiple Questions:**
```json
✗ "What's your favorite color and why do you like it and what does it remind you of?"
// Too much at once, split into multiple prompts
```

**Leading Questions:**
```json
✗ "You think pineapple on pizza is gross, right?"
// Assumes answer
```

**Unanswerable:**
```json
✗ "What will you be doing on March 15, 2047?"
// Too specific/impossible
```

---

## ✅ Quality Benchmarks

### Excellent Prompt Characteristics

An excellent prompt should:
1. **Instant comprehension** - Understood in < 3 seconds
2. **Engaging** - Want to answer/act it out
3. **Appropriate** - Matches deck tone
4. **Clear** - No ambiguity
5. **Concise** - No wasted words
6. **Universal enough** - Most players can relate
7. **Specific enough** - Has clear direction

### Examples of Excellence

**It Takes Tou:**
```json
"What song instantly brings back a memory for you?"
```
- Clear, specific, personal, engaging, appropriate length ✓

**Charades:**
```json
"Playing air guitar"
```
- Visual, actable, recognizable, fun, perfect length ✓

**Discussion:**
```json
"Best way to spend a rainy day"
```
- Debatable, personal preference, fun topic, great length ✓

**Trivia:**
```json
{
  "question": "What is the smallest country in the world by area?",
  "answer": "Vatican City",
  "points": 300
}
```
- Clear question, one answer, appropriate difficulty, factual ✓

---

## 🎓 Continuous Improvement

### Learn from Data

If analytics are enabled, monitor:
- **Skip rate** - Prompts skipped often may be unclear/uncomfortable
- **Play count** - Popular decks indicate winning themes
- **Completion rate** - Low completion = deck too long or boring

### Iterate Based on Feedback

**User says:** "Too many similar prompts"
→ **Fix:** Add more variety, different topics

**User says:** "Some questions too personal"
→ **Fix:** Move deep questions to separate "Deep Dive" deck

**User says:** "Charades too hard"
→ **Fix:** Add more easy prompts, balance difficulty

### A/B Testing Ideas

- Try different phrasings of same concept
- Test longer vs shorter prompts
- Mix tones within deck vs separate decks

---

## 📚 Resources & Inspiration

### Where to Find Ideas

**It Takes Tou:**
- Conversation card games (Table Topics, We're Not Really Strangers)
- Relationship books
- Therapy prompts
- Icebreaker questions

**Charades:**
- Popular culture lists
- Action verb lists
- Common nouns
- Movie/TV databases

**Discussion:**
- "Would You Rather" books
- Debate topics
- Reddit threads (r/AskReddit)
- Philosophy questions

**Trivia:**
- Jeopardy archives
- Trivia websites (Sporcle, JetPunk)
- General knowledge books
- Wikipedia "On This Day"

### Respect Copyright

- Don't copy prompts verbatim from paid products
- Inspiration is fine, plagiarism isn't
- Trivia facts are generally not copyrightable (but exact wording can be)

---

## 🛠️ Troubleshooting Common Issues

### "My prompts feel boring"

**Solutions:**
- Add specific details: "What's your dream?" → "If money wasn't an issue, what would you do tomorrow?"
- Use scenarios: "Favorite food?" → "You're on a deserted island, what's the one food you bring?"
- Add constraints: "Best movie?" → "Best movie from the 90s?"

### "Prompts are too similar"

**Solutions:**
- Categorize first: friendship, romance, family, goals, fears, etc.
- Aim for only 2-3 per sub-category
- Use variety checklist

### "Don't know if it's appropriate"

**Ask:**
- Would I be comfortable with my friend's parents seeing this?
  - Yes → `normal`
  - No → probably `spicy`
- Is this explicitly sexual?
  - Yes → definitely `spicy`
  - No → probably `normal`
- When in doubt, mark it `spicy` (better safe than sorry)

### "Charades prompt unclear"

**Test:** Can you mime it without using props/sounds?
- Yes → Good charades
- No → Rework or remove

---

## 📝 Final Checklist

Before finalizing content:

- [ ] Read every prompt aloud
- [ ] Check for typos
- [ ] Verify appropriate tone for deck
- [ ] Ensure variety (not repetitive)
- [ ] Proper length for game mode
- [ ] No offensive content (unless marked spicy)
- [ ] Inclusive language
- [ ] Clear and unambiguous
- [ ] Actually fun/engaging to answer
- [ ] Proper JSON formatting

---

*Great content is the heart of Toucan. Take time to craft prompts that create memorable moments for users!*
