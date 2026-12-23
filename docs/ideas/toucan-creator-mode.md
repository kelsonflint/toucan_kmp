# Toucan Creator Mode - Custom Content Design Document

*Premium feature for creating, sharing, and playing custom decks*

---

## Executive Summary

**Toucan Creator** is a premium feature that allows users to create custom decks for any Toucan game mode. Users can craft personalized prompts, share decks privately with friends, and (optionally) submit to a curated community library.

**Core Value Proposition:** "Make Toucan yours - create custom decks for your crew"

**Premium Selling Point:** This feature alone justifies the subscription for power users and friend groups with inside jokes, specific interests, or unique needs.

---

## 1. Vision & Philosophy

### The Opportunity

**Official decks can't cover everything:**
- Inside jokes specific to your friend group
- Niche interests (anime fans, D&D groups, specific fandoms)
- Cultural/language specific content
- Work teams with industry-specific humor
- Couples with personal memories
- Educational uses (teachers, tutors)

**Users want personalization:**
- "I wish there was a deck about our college days"
- "We need Office-themed prompts for our watch party"
- "Can we make one just about our trip to Italy?"
- "Our friend group has so many inside jokes"

### The Challenge

**User-generated content is risky:**
- Quality varies wildly
- Moderation is hard
- Inappropriate content spreads
- Copyright issues (using IP)
- Spam and low-effort content

### The Solution

**Tiered approach with safety rails:**

1. **Private Decks** (Default)
   - Create for yourself and friends only
   - Share via direct link/code
   - No moderation needed
   - Complete freedom

2. **Community Library** (Optional)
   - Curated submissions
   - Moderation queue
   - Quality standards
   - Upvoting/ratings
   - Featured collections

3. **Quality Tools**
   - Templates and guides
   - AI-assisted writing suggestions
   - Built-in content filters
   - Testing before sharing

---

## 2. Core Features

### 2.1 Creator Dashboard

```
╔════════════════════════════╗
║   🎨 CREATOR MODE          ║
║   Premium Feature          ║
║                            ║
║   Your Custom Decks:       ║
║                            ║
║   📚 Office Watch Party    ║
║   ToucanDrink • 45 prompts ║
║   Private • Played 12x     ║
║                            ║
║   💑 Our Relationship      ║
║   ItTakesTou • 30 prompts  ║
║   Private • Played 8x      ║
║                            ║
║   🎮 Gaming Squad          ║
║   ToucanDiscuss • 50 topics║
║   Shared with 6 friends    ║
║                            ║
║   [+ Create New Deck]      ║
║                            ║
║   ━━━━━━━━━━━━━━━━━━━━   ║
║   → Browse Community       ║
║   → Deck Templates         ║
║   → Creator Guide          ║
╚════════════════════════════╝
```

**Features:**
- List all custom decks
- Quick stats (plays, shares, ratings)
- Sort by game mode
- Duplicate/edit/delete

### 2.2 Deck Creation Flow

**Step 1: Choose Game Mode**

```
╔════════════════════════════╗
║   CREATE CUSTOM DECK       ║
║                            ║
║   Which game mode?         ║
║                            ║
║   [🍺 Toucan Drink]        ║
║   Party prompts & minigames║
║                            ║
║   [💑 It Takes Tou]        ║
║   Conversation questions   ║
║                            ║
║   [🎭 Toucan Charades]     ║
║   Acting prompts           ║
║                            ║
║   [💭 Toucan Discuss]      ║
║   Discussion topics        ║
║                            ║
║   [🧠 Toucan Trivia]       ║
║   Q&A trivia deck          ║
╚════════════════════════════╝
```

**Step 2: Deck Info**

```
╔════════════════════════════╗
║   DECK DETAILS             ║
║                            ║
║   Deck Name:               ║
║   [Office Watch Party___]  ║
║                            ║
║   Description:             ║
║   [Prompts inspired by___] ║
║   [The Office for our____] ║
║   [weekly watch parties__] ║
║                            ║
║   Icon: [🏢▼]              ║
║                            ║
║   Visibility:              ║
║   ⦿ Private (just me)      ║
║   ○ Shareable link         ║
║   ○ Submit to community    ║
║                            ║
║   [Continue to Prompts →]  ║
╚════════════════════════════╝
```

**Step 3: Add Prompts (Game Mode Specific)**

### 2.3 Prompt Editor (ToucanDrink Example)

```
╔════════════════════════════╗
║   OFFICE WATCH PARTY       ║
║   45 prompts • ToucanDrink ║
║                            ║
║   [+ Add Prompt]           ║
║                            ║
║   ━━━━━━━━━━━━━━━━━━━━   ║
║                            ║
║   Prompt #1 • Normal       ║
║   "Do your best Michael    ║
║    Scott impression"       ║
║   Targets: 1               ║
║   [Edit] [Delete] [Test]   ║
║                            ║
║   Prompt #2 • Minigame     ║
║   "Everyone: name a Dwight ║
║    quote. First to repeat  ║
║    drinks!"                ║
║   Targets: 0               ║
║   [Edit] [Delete] [Test]   ║
║                            ║
║   Prompt #3 • Normal       ║
║   "%s, recreate the Jim    ║
║    camera stare"           ║
║   Targets: 1               ║
║   [Edit] [Delete] [Test]   ║
║                            ║
║   ━━━━━━━━━━━━━━━━━━━━   ║
║   Progress: 45/50 prompts  ║
║   Tip: Aim for 30-50!      ║
╚════════════════════════════╝
```

**Individual Prompt Editor:**

```
╔════════════════════════════╗
║   EDIT PROMPT              ║
║                            ║
║   Prompt Type:             ║
║   [Normal ▼]               ║
║   • Normal                 ║
║   • Minigame               ║
║   • Virus                  ║
║   • Bottoms Up             ║
║   • Punishment             ║
║   • Spicy                  ║
║                            ║
║   Prompt Text:             ║
║   [Do your best Michael__] ║
║   [Scott impression______] ║
║                            ║
║   Player Targets:          ║
║   Use %s for names         ║
║   [1▼] targets (0-5)       ║
║                            ║
║   Preview:                 ║
║   "Alex, do your best      ║
║    Michael Scott           ║
║    impression"             ║
║                            ║
║   ✓ Looks good             ║
║   ⚠️ Too long (150+ chars) ║
║                            ║
║   [💡 Get Suggestions]     ║
║   [✓ Save] [Cancel]        ║
╚════════════════════════════╝
```

### 2.4 Game Mode Specific Editors

**It Takes Tou (Conversation):**

```
╔════════════════════════════╗
║   ADD QUESTION             ║
║                            ║
║   Question:                ║
║   [What's your favorite__] ║
║   [memory from when we___] ║
║   [first met?____________] ║
║                            ║
║   Character count: 58/150  ║
║                            ║
║   ✓ Open-ended            ║
║   ✓ Personal              ║
║   ✓ Clear                 ║
║                            ║
║   Tips:                    ║
║   • Ask "what/how/why"     ║
║   • Avoid yes/no questions ║
║   • Keep it under 100 chars║
║                            ║
║   [Save Question]          ║
╚════════════════════════════╝
```

**Toucan Charades (Acting):**

```
╔════════════════════════════╗
║   ADD CHARADES PROMPT      ║
║                            ║
║   What to act out:         ║
║   [Michael Scott_________] ║
║                            ║
║   Character count: 14/50   ║
║                            ║
║   ✓ Can be acted out      ║
║   ✓ Brief (2-6 words)     ║
║                            ║
║   Category (optional):     ║
║   [TV Characters ▼]        ║
║                            ║
║   Tips:                    ║
║   • Keep it short          ║
║   • Make it actable        ║
║   • No talking/sounds      ║
║                            ║
║   [Save Prompt]            ║
╚════════════════════════════╝
```

**Toucan Trivia (Q&A):**

```
╔════════════════════════════╗
║   ADD TRIVIA QUESTION      ║
║                            ║
║   Category:                ║
║   [The Office Episodes ▼]  ║
║                            ║
║   Question:                ║
║   [What item does Jim put] ║
║   [in Jello in the pilot?] ║
║                            ║
║   Answer:                  ║
║   [Stapler_______________] ║
║                            ║
║   Point Value:             ║
║   [100▼] [200] [300] [400] ║
║   [500]                    ║
║                            ║
║   ✓ Clear question        ║
║   ✓ Single answer         ║
║   ⚠️ Might be too easy (100)║
║                            ║
║   [Save Question]          ║
╚════════════════════════════╝
```

### 2.5 AI Writing Assistant

**"Get Suggestions" Feature:**

```
╔════════════════════════════╗
║   💡 WRITING ASSISTANT     ║
║                            ║
║   Your prompt:             ║
║   "Do a Michael Scott      ║
║    impression"             ║
║                            ║
║   Suggestions:             ║
║                            ║
║   ✨ "Do your best Michael ║
║      Scott 'That's what    ║
║      she said'"            ║
║   [Use This]               ║
║                            ║
║   ✨ "%s, give us your best║
║      'I am Beyoncé always'"║
║   [Use This]               ║
║                            ║
║   ✨ "Channel your inner   ║
║      World's Best Boss"    ║
║   [Use This]               ║
║                            ║
║   [More Suggestions]       ║
║   [Cancel]                 ║
╚════════════════════════════╝
```

**How It Works:**
- Local AI suggestions (no server needed)
- Based on existing deck patterns
- Improves phrasing, clarity, brevity
- Suggests variations
- Helps with writer's block

**What It Doesn't Do:**
- Generate entire decks (lazy)
- Replace creativity
- Make decisions for user
- Generate inappropriate content

### 2.6 Content Filters & Safety

**Automatic Content Screening:**

```
╔════════════════════════════╗
║   ⚠️ CONTENT WARNING       ║
║                            ║
║   This prompt may contain: ║
║   • Potentially offensive  ║
║     language               ║
║                            ║
║   Prompt:                  ║
║   "[flagged content]"      ║
║                            ║
║   Private decks: Your call ║
║   Public decks: Will be    ║
║   reviewed before approval ║
║                            ║
║   Mark as "Spicy" (18+)?   ║
║   [Yes] [No] [Edit Prompt] ║
╚════════════════════════════╝
```

**Filter Levels:**

1. **Block List** (Hard blocks)
   - Slurs, hate speech
   - Illegal content references
   - Extreme violence
   - Cannot save these prompts

2. **Warning List** (Soft flags)
   - Adult language
   - Sexual content
   - Alcohol/drug references
   - Can save, must mark as "Spicy"

3. **Review Queue** (For public submission)
   - All public decks manually reviewed
   - Rejected decks get feedback
   - Appeals process

**Privacy-First:**
- Filters run locally (no server)
- Private decks never sent to server
- Only public submissions reviewed by humans

### 2.7 Testing Your Deck

**Test Mode:**

```
╔════════════════════════════╗
║   🧪 TEST YOUR DECK        ║
║                            ║
║   Office Watch Party       ║
║   45 prompts • ToucanDrink ║
║                            ║
║   Add test players:        ║
║   • Alex                   ║
║   • Jordan                 ║
║   • Casey                  ║
║   [+ Add Player]           ║
║                            ║
║   [Start Test Game]        ║
║                            ║
║   This will let you:       ║
║   • See how prompts flow   ║
║   • Check %s interpolation ║
║   • Spot typos/issues      ║
║   • Make sure it's fun!    ║
╚════════════════════════════╝
```

**In Test Mode:**
- Play through prompts like real game
- Flag prompts for editing
- See player name interpolation
- Jump to specific prompts
- Exit anytime to edit

**Post-Test:**
```
╔════════════════════════════╗
║   TEST COMPLETE            ║
║                            ║
║   You tested 12/45 prompts ║
║                            ║
║   Flagged for review:      ║
║   • Prompt #7 (typo)       ║
║   • Prompt #23 (too long)  ║
║                            ║
║   [Review Flagged Prompts] ║
║   [Publish Deck]           ║
╚════════════════════════════╝
```

---

## 3. Sharing & Distribution

### 3.1 Private Sharing

**Share with Friends:**

```
╔════════════════════════════╗
║   SHARE DECK               ║
║                            ║
║   Office Watch Party       ║
║                            ║
║   Share via:               ║
║                            ║
║   [📱 Share Link]          ║
║   Creates unique URL       ║
║                            ║
║   [🔢 Share Code]          ║
║   6-digit code: TOU247     ║
║                            ║
║   [💬 Send Direct]         ║
║   Text/Email specific      ║
║   friends                  ║
║                            ║
║   Privacy:                 ║
║   ⦿ Anyone with link       ║
║   ○ Only specific friends  ║
║   ○ Password protected     ║
╚════════════════════════════╝
```

**Import via Code:**

```
╔════════════════════════════╗
║   IMPORT DECK              ║
║                            ║
║   Enter share code:        ║
║   [TOU247________________] ║
║                            ║
║   [Import Deck]            ║
║                            ║
║   ━━━━━━━━━━━━━━━━━━━━   ║
║                            ║
║   Or paste share link:     ║
║   [toucan.app/deck/xyz___] ║
╚════════════════════════════╝
```

**After Import:**
```
╔════════════════════════════╗
║   ✓ DECK IMPORTED          ║
║                            ║
║   Office Watch Party       ║
║   by @alexcreates          ║
║                            ║
║   45 prompts • ToucanDrink ║
║                            ║
║   This deck is now in your ║
║   library. You can:        ║
║                            ║
║   [Play Now]               ║
║   [View Prompts]           ║
║   [Duplicate & Edit]       ║
╚════════════════════════════╝
```

### 3.2 Community Library

**Browse Community Decks:**

```
╔════════════════════════════╗
║   🌍 COMMUNITY LIBRARY     ║
║                            ║
║   Filter:                  ║
║   [All Modes ▼] [Popular ▼]║
║                            ║
║   ━━━━━━━━━━━━━━━━━━━━   ║
║                            ║
║   ⭐ FEATURED              ║
║                            ║
║   🎮 Gaming Night          ║
║   ToucanDrink • 52 prompts ║
║   by @gamergirl            ║
║   ⭐ 4.8 (234 plays)       ║
║                            ║
║   🎬 Movie Buff Marathon   ║
║   ToucanTrivia • 150 Qs    ║
║   by @cinephile            ║
║   ⭐ 4.9 (512 plays)       ║
║                            ║
║   ━━━━━━━━━━━━━━━━━━━━   ║
║                            ║
║   NEW THIS WEEK            ║
║   [Show more →]            ║
╚════════════════════════════╝
```

**Deck Detail Page:**

```
╔════════════════════════════╗
║   🎮 GAMING NIGHT          ║
║   ToucanDrink              ║
║                            ║
║   by @gamergirl            ║
║   Created: Jan 15, 2025    ║
║                            ║
║   ⭐⭐⭐⭐⭐ 4.8/5.0        ║
║   234 plays • 89 favorites ║
║                            ║
║   Description:             ║
║   "Perfect for gamer friend║
║   groups! References LOL,  ║
║   Fortnite, retro games,   ║
║   and esports culture."    ║
║                            ║
║   Contains: 52 prompts     ║
║   • 30 Normal              ║
║   • 15 Minigame            ║
║   • 5 Virus                ║
║   • 2 Bottoms Up           ║
║                            ║
║   Tags: Gaming, Esports,   ║
║   Retro, Multiplayer       ║
║                            ║
║   [⬇️ Download] [⭐ Favorite]║
║   [👁️ Preview Prompts]     ║
║   [🚩 Report]              ║
╚════════════════════════════╝
```

**Preview Prompts:**
```
╔════════════════════════════╗
║   PREVIEW: GAMING NIGHT    ║
║                            ║
║   Sample prompts (5/52):   ║
║                            ║
║   1. "Do your best rage-   ║
║      quit impression"      ║
║                            ║
║   2. "Everyone: name a     ║
║      battle royale game.   ║
║      Last one drinks!"     ║
║                            ║
║   3. "%s, explain what     ║
║      'GG EZ' means to %s"  ║
║                            ║
║   [See Full Deck →]        ║
║   (Premium required)       ║
║                            ║
║   [Download Deck]          ║
╚════════════════════════════╝
```

### 3.3 Submission & Moderation

**Submit to Community:**

```
╔════════════════════════════╗
║   SUBMIT TO COMMUNITY      ║
║                            ║
║   Gaming Night             ║
║   52 prompts • ToucanDrink ║
║                            ║
║   Checklist:               ║
║   ✓ 30+ prompts            ║
║   ✓ Tested with friends    ║
║   ✓ No inappropriate       ║
║     content (or marked 18+)║
║   ✓ Original content       ║
║   ⚠️ Add tags (0/3 min)    ║
║                            ║
║   Add Tags:                ║
║   [Gaming] [Esports] [___] ║
║                            ║
║   Content Rating:          ║
║   ⦿ Everyone               ║
║   ○ 18+ (Spicy)            ║
║                            ║
║   [Submit for Review]      ║
║                            ║
║   Review takes 2-5 days    ║
╚════════════════════════════╝
```

**Moderation Queue (Admin View):**

```
╔════════════════════════════╗
║   MODERATION QUEUE         ║
║                            ║
║   Pending: 47 decks        ║
║                            ║
║   Gaming Night             ║
║   by @gamergirl            ║
║   ToucanDrink • 52 prompts ║
║   Submitted: 2 days ago    ║
║                            ║
║   [Review Prompts]         ║
║                            ║
║   Auto-scan results:       ║
║   ✓ No blocked content     ║
║   ⚠️ 3 flagged for review  ║
║   ✓ Meets length req       ║
║                            ║
║   [✓ Approve] [✗ Reject]   ║
║   [📝 Request Changes]     ║
╚════════════════════════════╝
```

**Rejection Feedback:**

```
╔════════════════════════════╗
║   SUBMISSION STATUS        ║
║                            ║
║   Gaming Night             ║
║   Status: Changes Requested║
║                            ║
║   Feedback:                ║
║   "Great deck! A few items:║
║                            ║
║   1. Prompt #23 contains   ║
║      copyrighted lyrics.   ║
║      Please rephrase.      ║
║                            ║
║   2. Prompts #31-33 are    ║
║      very similar. Consider║
║      varying them.         ║
║                            ║
║   3. Consider adding 5-10  ║
║      more prompts for      ║
║      variety."             ║
║                            ║
║   [Edit Deck] [Resubmit]   ║
╚════════════════════════════╝
```

---

## 4. Quality Assurance Tools

### 4.1 Deck Health Score

**Automatic Analysis:**

```
╔════════════════════════════╗
║   DECK HEALTH              ║
║                            ║
║   Office Watch Party       ║
║   Overall: 85/100 ⭐⭐⭐⭐  ║
║                            ║
║   ✓ Length: 45 prompts     ║
║   Good variety             ║
║                            ║
║   ✓ Type Mix: Balanced     ║
║   60% Normal, 30% Minigame,║
║   10% Special              ║
║                            ║
║   ⚠️ Variety: Medium       ║
║   Some prompts are similar ║
║   → See suggestions        ║
║                            ║
║   ✓ Readability: Excellent ║
║   Average 45 chars/prompt  ║
║                            ║
║   ✓ Player Targets: Good   ║
║   Mix of 0-2 targets       ║
║                            ║
║   [View Details]           ║
╚════════════════════════════╝
```

**Detailed Suggestions:**

```
╔════════════════════════════╗
║   IMPROVEMENT TIPS         ║
║                            ║
║   Similar Prompts:         ║
║                            ║
║   Prompts #12 and #27      ║
║   both involve Jim pranks. ║
║   Consider varying one.    ║
║   [View & Edit]            ║
║                            ║
║   Prompts #8, #19, #33     ║
║   all reference quotes.    ║
║   Mix in actions/games?    ║
║   [View & Edit]            ║
║                            ║
║   ━━━━━━━━━━━━━━━━━━━━   ║
║                            ║
║   Recommendations:         ║
║   • Add 2-3 "Virus" prompts║
║   • Try a "Bottoms Up"     ║
║   • Vary prompt lengths    ║
╚════════════════════════════╝
```

### 4.2 Plagiarism Detection

**Check Against Official Decks:**

```
╔════════════════════════════╗
║   ⚠️ SIMILARITY DETECTED   ║
║                            ║
║   Your prompt:             ║
║   "Do your best Dwight     ║
║    impression"             ║
║                            ║
║   Similar to official deck:║
║   "Getting Started" deck   ║
║   "Do an impression of %s" ║
║                            ║
║   Similarity: 65%          ║
║                            ║
║   This is okay for private ║
║   decks, but won't be      ║
║   approved for community.  ║
║                            ║
║   [Keep It] [Edit] [Remove]║
╚════════════════════════════╝
```

**Why This Matters:**
- Prevents copying official decks
- Encourages originality
- Protects premium value
- Only blocks public submissions, not private decks

### 4.3 Collaborative Feedback

**Beta Testing Feature:**

```
╔════════════════════════════╗
║   BETA TEST YOUR DECK      ║
║                            ║
║   Gaming Night             ║
║                            ║
║   Invite friends to test:  ║
║                            ║
║   [Invite Beta Testers]    ║
║                            ║
║   Testers can:             ║
║   • Play through the deck  ║
║   • Leave feedback         ║
║   • Rate individual prompts║
║   • Suggest edits          ║
║                            ║
║   You stay in control -    ║
║   accept/reject feedback.  ║
╚════════════════════════════╝
```

**Tester Feedback View:**

```
╔════════════════════════════╗
║   FEEDBACK: GAMING NIGHT   ║
║                            ║
║   From @buddy_alex:        ║
║                            ║
║   Overall: ⭐⭐⭐⭐⭐       ║
║   "This deck is hilarious! ║
║   Perfect for our crew."   ║
║                            ║
║   Prompt #7 feedback:      ║
║   "Typo: 'Fornte' → should ║
║    be 'Fortnite'"          ║
║   [Fix Typo]               ║
║                            ║
║   Prompt #23 feedback:     ║
║   "This one fell flat. Too ║
║    obscure a reference."   ║
║   [Edit] [Remove] [Keep]   ║
╚════════════════════════════╝
```

---

## 5. Premium Integration

### 5.1 Why Premium?

**Free users get:**
- All official decks
- Play all game modes
- Import shared decks from friends
- Preview community decks

**Premium users get:**
- ✨ **Create unlimited custom decks**
- Share with unlimited friends
- Download from community library
- Submit to community (with approval)
- Advanced creator tools (AI assist, health score)
- Priority support for creators

### 5.2 Upsell Flow

**When Free User Tries to Create:**

```
╔════════════════════════════╗
║   🎨 CREATOR MODE           ║
║   Premium Feature           ║
║                             ║
║   Create custom decks for   ║
║   your unique friend group, ║
║   inside jokes, and special ║
║   occasions.                ║
║                             ║
║   Premium Includes:         ║
║   ✓ Unlimited custom decks  ║
║   ✓ Share with friends      ║
║   ✓ Community library access║
║   ✓ AI writing assistant    ║
║   ✓ All official decks      ║
║                             ║
║   [Upgrade to Premium]      ║
║   $4.99/mo or $39.99/year   ║
║                             ║
║   [Learn More] [Not Now]    ║
╚═════════════════════════════╝
```

**When Viewing Community Deck:**

```
╔════════════════════════════╗
║   🌍 COMMUNITY DECK         ║
║                             ║
║   Gaming Night              ║
║   ⭐⭐⭐⭐⭐ 4.8/5          ║
║                             ║
║   [Preview Prompts] (Free)  ║
║   [Download] 🔒 Premium     ║
║                             ║
║   Want access to 500+       ║
║   community-created decks?  ║
║                             ║
║   [Upgrade to Premium]      ║
╚═════════════════════════════╝
```

### 5.3 Creator Incentives

**Creator Badges:**

```
Top Creator 🏆 - 100+ downloads
Rising Star ⭐ - 50+ downloads
Community Favorite ❤️ - 4.5+ rating
Prolific 📚 - 10+ published decks
Helpful 🤝 - High feedback rating
```

**Creator Leaderboard:**

```
╔════════════════════════════╗
║   🏆 TOP CREATORS          ║
║                            ║
║   This Month:              ║
║                            ║
║   1. @gamergirl            ║
║      5 decks • 2.3k plays  ║
║      🏆 Top Creator        ║
║                            ║
║   2. @triviaking           ║
║      12 decks • 1.8k plays ║
║      📚 Prolific           ║
║                            ║
║   3. @partypro             ║
║      3 decks • 1.5k plays  ║
║      ❤️ Community Favorite ║
║                            ║
║   [View Full Leaderboard]  ║
╚════════════════════════════╝
```

**No Monetary Rewards:**
- Badges and recognition only
- Keeps it about community, not profit
- Avoids spam/low-quality content farms
- Premium subscription is the business model

---

## 6. Technical Implementation

### 6.1 Data Models

```kotlin
// Custom deck models
data class CustomDeck(
    val id: String,
    val authorId: String,
    val authorUsername: String,
    val gameMode: GameMode,
    val name: String,
    val description: String,
    val icon: String,
    val visibility: DeckVisibility,
    val prompts: List<CustomPrompt>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val playCount: Int = 0,
    val shareCount: Int = 0,
    val rating: Float? = null,
    val ratingCount: Int = 0,
    val tags: List<String> = emptyList(),
    val contentRating: ContentRating = ContentRating.EVERYONE,
    val status: DeckStatus = DeckStatus.PRIVATE
)

enum class DeckVisibility {
    PRIVATE,           // Only creator
    SHAREABLE,         // Anyone with link
    COMMUNITY_PENDING, // Submitted for review
    COMMUNITY_APPROVED // Live in community
}

enum class DeckStatus {
    PRIVATE,
    PENDING_REVIEW,
    APPROVED,
    REJECTED,
    CHANGES_REQUESTED
}

enum class ContentRating {
    EVERYONE,
    TEEN,
    MATURE,
    EIGHTEEN_PLUS
}

// Custom prompts (extends base Prompt)
data class CustomPrompt(
    val id: String,
    val text: String,
    val type: PromptType,
    val numTargets: Int,
    val secondary: String? = null, // For virus prompts
    val creatorNotes: String? = null,
    val feedbackScore: Float? = null
)

// Sharing
data class DeckShare(
    val deckId: String,
    val shareCode: String, // 6-digit code
    val shareUrl: String,
    val createdAt: LocalDateTime,
    val expiresAt: LocalDateTime? = null,
    val accessCount: Int = 0,
    val password: String? = null
)

// Community ratings
data class DeckRating(
    val deckId: String,
    val userId: String,
    val rating: Float, // 1-5 stars
    val review: String? = null,
    val helpful: Int = 0, // Upvotes on review
    val createdAt: LocalDateTime
)

// Moderation
data class ModerationReview(
    val deckId: String,
    val reviewerId: String,
    val status: ModerationStatus,
    val feedback: String? = null,
    val flaggedPrompts: List<String> = emptyList(),
    val reviewedAt: LocalDateTime
)

enum class ModerationStatus {
    PENDING,
    APPROVED,
    REJECTED,
    CHANGES_REQUESTED
}
```

### 6.2 Repository Interface

```kotlin
interface CustomDeckRepository {
    // CRUD operations
    suspend fun createDeck(deck: CustomDeck): Result<CustomDeck>
    suspend fun updateDeck(deckId: String, updates: CustomDeck): Result<CustomDeck>
    suspend fun deleteDeck(deckId: String): Result<Unit>
    suspend fun getDeck(deckId: String): Result<CustomDeck>
    suspend fun getUserDecks(userId: String): Result<List<CustomDeck>>

    // Prompts
    suspend fun addPrompt(deckId: String, prompt: CustomPrompt): Result<Unit>
    suspend fun updatePrompt(deckId: String, promptId: String, prompt: CustomPrompt): Result<Unit>
    suspend fun deletePrompt(deckId: String, promptId: String): Result<Unit>
    suspend fun reorderPrompts(deckId: String, promptIds: List<String>): Result<Unit>

    // Sharing
    suspend fun createShareLink(deckId: String, options: ShareOptions): Result<DeckShare>
    suspend fun getDeckByShareCode(code: String): Result<CustomDeck>
    suspend fun importDeck(shareCode: String, userId: String): Result<CustomDeck>

    // Community
    suspend fun submitToComnity(deckId: String): Result<Unit>
    suspend fun getCommunityDecks(filters: CommunityFilters): Result<List<CustomDeck>>
    suspend fun getFeaturedDecks(): Result<List<CustomDeck>>
    suspend fun searchDecks(query: String, filters: CommunityFilters): Result<List<CustomDeck>>

    // Ratings
    suspend fun rateDeck(deckId: String, rating: DeckRating): Result<Unit>
    suspend fun getDeckRatings(deckId: String): Result<List<DeckRating>>

    // Analytics
    suspend fun incrementPlayCount(deckId: String): Result<Unit>
    suspend fun getDeckStats(deckId: String): Result<DeckStats>
    suspend fun getCreatorStats(userId: String): Result<CreatorStats>

    // Moderation (admin only)
    suspend fun getPendingDecks(): Result<List<CustomDeck>>
    suspend fun reviewDeck(deckId: String, review: ModerationReview): Result<Unit>

    // Content filters
    suspend fun scanPromptContent(text: String): ContentScanResult
    suspend fun checkDeckHealth(deckId: String): DeckHealthScore
}

data class DeckStats(
    val playCount: Int,
    val shareCount: Int,
    val downloadCount: Int,
    val averageRating: Float,
    val ratingCount: Int,
    val favoriteCount: Int
)

data class CreatorStats(
    val totalDecks: Int,
    val publishedDecks: Int,
    val totalPlays: Int,
    val totalDownloads: Int,
    val averageRating: Float,
    val badges: List<CreatorBadge>
)

data class ContentScanResult(
    val isBlocked: Boolean,
    val isFlagged: Boolean,
    val flags: List<ContentFlag>,
    val suggestedRating: ContentRating
)

enum class ContentFlag {
    ADULT_LANGUAGE,
    SEXUAL_CONTENT,
    VIOLENCE,
    DRUGS_ALCOHOL,
    HATE_SPEECH,
    COPYRIGHTED_CONTENT
}

data class DeckHealthScore(
    val overall: Int, // 0-100
    val length: HealthMetric,
    val variety: HealthMetric,
    val readability: HealthMetric,
    val balance: HealthMetric,
    val suggestions: List<String>
)

data class HealthMetric(
    val score: Int,
    val status: MetricStatus,
    val details: String
)

enum class MetricStatus {
    EXCELLENT, GOOD, FAIR, NEEDS_IMPROVEMENT
}
```

### 6.3 Backend Architecture

**Storage:**

```
Firebase/Supabase:

users/
  {userId}/
    profile
    customDecks/
      {deckId}/
        metadata
        prompts/
          {promptId}
        stats
        shares/
          {shareId}

community/
  decks/
    {deckId}/ (public decks only)

  ratings/
    {deckId}/
      {ratingId}

moderation/
  pending/
    {deckId}
  reviews/
    {reviewId}

leaderboard/
  creators/
    {userId} → stats
```

**Security Rules:**

```javascript
// Users can only edit their own decks
match /users/{userId}/customDecks/{deckId} {
  allow read: if request.auth.uid == userId;
  allow write: if request.auth.uid == userId
                && request.auth.token.premium == true;
}

// Community decks are public read
match /community/decks/{deckId} {
  allow read: if request.auth != null;
  allow write: if false; // Only via cloud function
}

// Ratings require premium
match /community/ratings/{deckId}/{ratingId} {
  allow read: if request.auth != null;
  allow write: if request.auth.token.premium == true;
}
```

**Cloud Functions:**

```typescript
// Submit deck to community
export const submitDeckToCommity = functions.https.onCall(async (data, context) => {
  // Verify premium user
  if (!context.auth.token.premium) {
    throw new functions.https.HttpsError('permission-denied', 'Premium required');
  }

  const { deckId } = data;

  // Run content scan
  const scanResult = await scanDeckContent(deckId);

  if (scanResult.isBlocked) {
    throw new functions.https.HttpsError('invalid-argument', 'Contains blocked content');
  }

  // Add to moderation queue
  await db.collection('moderation/pending').doc(deckId).set({
    deckId,
    userId: context.auth.uid,
    submittedAt: FieldValue.serverTimestamp(),
    scanResults: scanResult,
    status: 'pending'
  });

  return { success: true };
});

// Download community deck
export const downloadCommunityDeck = functions.https.onCall(async (data, context) => {
  if (!context.auth.token.premium) {
    throw new functions.https.HttpsError('permission-denied', 'Premium required');
  }

  const { deckId } = data;

  // Copy to user's library
  const deck = await getCommunityDeck(deckId);
  await db.doc(`users/${context.auth.uid}/customDecks/${deckId}`).set(deck);

  // Increment download count
  await db.doc(`community/decks/${deckId}`).update({
    downloadCount: FieldValue.increment(1)
  });

  return { success: true, deck };
});
```

### 6.4 AI Content Assistant

**Local AI Model:**
- Run on-device using Core ML (iOS) / ML Kit (Android)
- No server calls (privacy + speed)
- Small model (~50MB)
- Trained on existing Toucan prompts

**Capabilities:**
- Suggest phrasing improvements
- Check grammar/spelling
- Detect duplicate/similar prompts
- Suggest variations
- Content classification (type detection)

**Not Generative:**
- Doesn't create entire prompts from scratch
- Augments user's writing, not replaces
- Prevents lazy AI-generated decks

---

## 7. User Flows

### 7.1 Creating First Custom Deck

```
1. User taps "Creator Mode" from menu
   ↓
2. Premium check
   - If free → Show upgrade screen
   - If premium → Continue
   ↓
3. Choose game mode (ToucanDrink, ItTakesTou, etc.)
   ↓
4. Enter deck details (name, description, icon)
   ↓
5. Add first prompt
   - Use editor for chosen game mode
   - AI suggestions available
   - Content scan runs automatically
   ↓
6. Add more prompts (repeat step 5)
   ↓
7. Health check shows deck quality
   ↓
8. Test deck (optional but recommended)
   ↓
9. Save deck
   ↓
10. Choose visibility (Private / Shareable / Submit to Community)
    ↓
11. Done! Deck appears in library
```

### 7.2 Sharing with Friends

```
1. Open custom deck from library
   ↓
2. Tap "Share" button
   ↓
3. Choose sharing method:
   - Generate share code (TOU247)
   - Create share link
   - Send directly via Messages/Email
   ↓
4. Set privacy options
   - Anyone with link
   - Password protect
   - Expire after X days
   ↓
5. Share code/link with friends
   ↓
6. Friend receives code/link
   ↓
7. Friend opens Toucan app
   ↓
8. Taps "Import Deck"
   ↓
9. Enters code or pastes link
   ↓
10. Deck imports to their library
    ↓
11. Can play immediately
```

### 7.3 Discovering Community Decks

```
1. User taps "Community Library" (Premium only)
   ↓
2. Browse featured/trending/new decks
   ↓
3. Filter by game mode, tags, rating
   ↓
4. Tap deck to view details
   ↓
5. Read description, see stats, preview prompts
   ↓
6. Tap "Download"
   ↓
7. Deck copies to user's library
   ↓
8. Can play, duplicate & edit, or favorite
   ↓
9. Optionally rate/review deck
```

### 7.4 Submitting to Community

```
1. Create custom deck (must have 30+ prompts)
   ↓
2. Test with friends (recommended)
   ↓
3. Run deck health check
   ↓
4. Fix any flagged issues
   ↓
5. Tap "Submit to Community"
   ↓
6. Add tags (3+ required)
   ↓
7. Confirm content rating
   ↓
8. Submit
   ↓
9. Enters moderation queue
   ↓
10. Wait 2-5 days for review
    ↓
11. Receive notification:
    - Approved → Goes live in community
    - Changes Requested → Edit and resubmit
    - Rejected → Feedback provided
```

---

## 8. Moderation Strategy

### 8.1 Three-Layer System

**Layer 1: Automated Content Filtering**
- Runs locally before save
- Blocks hard violations (slurs, illegal content)
- Flags soft violations (adult content, violence)
- Required content rating based on flags
- **Goal:** Catch 90% of issues before human review

**Layer 2: Community Reporting**
- Report button on all public decks
- Users flag inappropriate content
- Auto-hide after 3+ reports (pending review)
- False reports penalized
- **Goal:** Crowdsourced quality control

**Layer 3: Human Moderation**
- All community submissions manually reviewed
- Trained moderators use guidelines
- Feedback provided for rejections
- Appeals process for creators
- **Goal:** High-quality community library

### 8.2 Moderation Guidelines

**Approve If:**
- Original content
- Meets quality standards (30+ prompts, variety, readability)
- Appropriate content (or correctly rated 18+)
- No copyright violations
- Follows community guidelines

**Request Changes If:**
- Minor issues (typos, formatting)
- Some prompts need revision
- Needs better variety
- Under minimum length
- Unclear descriptions/tags

**Reject If:**
- Plagiarized (copied official decks or others)
- Hate speech, harassment
- Illegal content references
- Spam/low effort
- Major copyright violations
- Misleading content rating

### 8.3 Moderator Dashboard

```
╔════════════════════════════╗
║   MODERATOR DASHBOARD      ║
║                            ║
║   Queue: 47 pending        ║
║   Today: 12 reviewed       ║
║                            ║
║   [Next Deck to Review →]  ║
║                            ║
║   Recent Activity:         ║
║   ✓ Approved "Gaming Night"║
║   ✗ Rejected "Test Deck 1" ║
║   📝 Changes: "Movie Trivia"║
║                            ║
║   Reports: 3 new           ║
║   [Review Reports →]       ║
╚════════════════════════════╝
```

**Review Interface:**

```
╔════════════════════════════╗
║   REVIEW: GAMING NIGHT     ║
║                            ║
║   by @gamergirl            ║
║   ToucanDrink • 52 prompts ║
║   Submitted: 2 days ago    ║
║                            ║
║   Auto-scan:               ║
║   ✓ No blocked content     ║
║   ⚠️ 3 prompts flagged     ║
║                            ║
║   [View All Prompts]       ║
║   [View Flagged Only]      ║
║                            ║
║   Quality Check:           ║
║   ✓ 52 prompts (min: 30)   ║
║   ✓ Good variety           ║
║   ✓ Tagged appropriately   ║
║   ⚠️ Similarity to "Bar    ║
║      Night" official deck  ║
║                            ║
║   Decision:                ║
║   [✓ Approve]              ║
║   [📝 Request Changes]     ║
║   [✗ Reject]               ║
╚════════════════════════════╝
```

### 8.4 Creator Guidelines

**Provided to all creators:**

```
TOUCAN CREATOR GUIDELINES

✓ DO:
• Create original content
• Test your deck before submitting
• Use clear, concise language
• Tag accurately
• Rate content appropriately (18+ if spicy)
• Provide helpful descriptions
• Credit inspiration (if applicable)
• Respond to feedback

✗ DON'T:
• Copy official Toucan decks
• Plagiarize other creators
• Include hate speech, harassment
• Reference illegal activities
• Spam or submit low-effort content
• Mislead with tags/descriptions
• Violate copyright (lyrics, movie quotes, etc.)
• Submit untested decks

Quality Standards:
• Minimum 30 prompts
• Variety of types/topics
• Clear readability
• Appropriate for chosen game mode
• Tested with real players (recommended)

Remember: Quality over quantity!
The community appreciates well-crafted,
thoughtful decks.
```

---

## 9. Launch Strategy

### Phase 1: Private Beta (Week 1-2)

**Limited release to existing premium users:**
- 100 selected users get early access
- Private decks only (no community yet)
- Gather feedback on editor UX
- Fix bugs, improve tools

**Goals:**
- Validate core editor experience
- Test AI assistant
- Ensure stability
- Collect quality decks for community seed

### Phase 2: Premium Launch (Week 3-4)

**Full rollout to all premium users:**
- Creator mode available to all premium
- Private + shareable decks enabled
- Moderation team trained
- Community submissions open (but limited capacity)

**Marketing:**
- Email to all premium users
- In-app announcement
- Social media campaign
- "Create your own" as premium benefit

### Phase 3: Community Library (Week 5-8)

**Soft launch of public library:**
- Seed with 20-30 curated decks (from beta)
- Open community submissions
- Featured collections
- Creator leaderboard

**Moderation at scale:**
- Build moderation queue
- Train additional moderators
- Automated filtering improvements
- Community reporting enabled

### Phase 4: Optimization (Week 9+)

**Based on data:**
- Improve AI suggestions
- Enhance discovery (search, filters)
- Add creator tools based on feedback
- Scale moderation as needed

---

## 10. Success Metrics

### 10.1 Creator Adoption

**Target:**
- 20% of premium users create at least one deck
- 10% create 3+ decks
- 5% submit to community

**Measures:**
- Decks created per user
- Deck completion rate (started vs published)
- Time to first deck
- Repeat creators

### 10.2 Sharing & Engagement

**Target:**
- 50% of custom decks are shared with friends
- Average 3 friends per share
- 30% of imports result in deck plays

**Measures:**
- Share codes generated
- Deck imports via code/link
- Play count of custom vs official decks

### 10.3 Community Health

**Target:**
- 100+ approved community decks in first 3 months
- 4.0+ average rating on community decks
- <5% rejection rate after month 1 (users learn standards)

**Measures:**
- Submissions vs approvals
- Average deck rating
- Download count per deck
- Report rate (lower is better)

### 10.4 Premium Value

**Target:**
- Creator mode drives 15% of premium conversions
- Creators have 2x retention vs non-creators
- "Create custom decks" mentioned in 20% of positive reviews

**Measures:**
- Attribution of premium purchases
- Retention by creator status
- App Store review sentiment

---

## 11. Risks & Mitigation

### Risk 1: Low-Quality Content Flood

**Risk:** Community filled with spam, low-effort decks

**Mitigation:**
- Minimum 30 prompt requirement
- Health score visible to creators
- Moderation queue catches bad decks
- Community ratings surface best content
- Featured collections curated by team

### Risk 2: Inappropriate Content

**Risk:** NSFW or offensive content slips through

**Mitigation:**
- Multi-layer filtering (automated + human)
- Clear content rating system
- Community reporting
- Fast takedown process
- Creator penalties for violations

### Risk 3: Copyright Issues

**Risk:** Users submit decks with copyrighted content

**Mitigation:**
- Guidelines explicitly prohibit
- Automated similarity detection
- Moderators trained to spot IP
- DMCA takedown process
- Creator education

### Risk 4: Low Adoption

**Risk:** Premium users don't create content

**Mitigation:**
- Easy onboarding (templates, guides)
- AI assistant reduces friction
- Showcase community creations
- Social proof (leaderboards, badges)
- Direct user feedback to improve tools

### Risk 5: Moderation Overload

**Risk:** Can't keep up with submissions

**Mitigation:**
- Start with limited beta
- Scale moderation team gradually
- Improve automated filtering
- Community voting system (future)
- Adjust submission limits if needed

---

## 12. Future Enhancements

### 12.1 Collaborative Decks

**Concept:** Multiple creators work on one deck

**Features:**
- Invite co-creators
- Real-time collaborative editing
- Permission levels (edit vs suggest)
- Version history
- Merge conflict resolution

**Use Case:**
- Friend groups build together
- Event planning teams
- Teachers collaborate on educational decks

### 12.2 Deck Variants/Remixes

**Concept:** Fork existing decks and modify

**Features:**
- "Remix this deck" button
- Attribution to original creator
- Tracks variant lineage
- Compare to original

**Use Case:**
- Adapt official deck to your group
- Localize deck for different language/culture
- Create "hard mode" variant

### 12.3 Seasonal/Event Decks

**Concept:** Time-limited themed decks

**Features:**
- Halloween, NYE, Summer themes
- Auto-suggest seasonal content
- Limited-time featured collections
- Countdown timers

**Use Case:**
- Holiday parties
- Summer BBQs
- Special events

### 12.4 Educational Mode

**Concept:** Decks for learning, not just fun

**Features:**
- Language learning decks
- Quiz/test prep
- Educational trivia
- Classroom-appropriate filtering

**Use Case:**
- Teachers use Toucan in class
- Language exchange groups
- Study groups

### 12.5 Deck Analytics

**Concept:** Insights for creators

**Features:**
- Which prompts get skipped most
- Player feedback on individual prompts
- Heatmap of plays over time
- Demographics (if permitted)

**Use Case:**
- Improve deck quality
- Understand audience
- Optimize content

---

## 13. Conclusion

**Toucan Creator Mode** transforms users from consumers into creators, giving them tools to make Toucan truly their own.

**Why This Works:**

1. **Premium Justification** - Strong selling point for subscription
2. **User Investment** - Creating content = deeper engagement
3. **Infinite Content** - Users generate value for each other
4. **Viral Sharing** - "Check out this deck I made!"
5. **Community Building** - Creators become advocates

**Keys to Success:**

1. **Make it easy** - Great editor, AI assist, templates
2. **Keep it safe** - Multi-layer moderation, clear guidelines
3. **Celebrate creators** - Badges, leaderboards, featured decks
4. **Quality over quantity** - High standards for community library
5. **Start small, scale smart** - Beta → Premium → Community

**Development Estimate:** 8-10 weeks
- Week 1-3: Core editor + private decks
- Week 4-5: Sharing system
- Week 6-7: Community library
- Week 8-9: Moderation tools
- Week 10: Polish + launch

**Next Steps:**
1. Approve design
2. Build MVP editor (private decks only)
3. Beta test with 100 users
4. Iterate on feedback
5. Build community layer
6. Train moderation team
7. Launch to premium users

---

**Let users make Toucan theirs.** 🎨🦜

*The best content for your friend group is content made BY your friend group.*
