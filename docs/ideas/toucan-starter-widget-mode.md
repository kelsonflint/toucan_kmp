# Toucan Starter - Widget Mode Design Document

*Your pocket conversation starter - always ready on your home screen*

---

## Executive Summary

**Toucan Starter** is a dead-simple solo mode that lives as a home screen widget. It delivers one interesting conversation starter or icebreaker question at a time, helping users be more interesting, confident, and connected in social situations.

**Core Value Proposition:** "Never run out of things to say"

**Key Differentiator:** Widget-first design - the question lives on your home screen, ready whenever you need it.

---

## 1. Vision & Concept

### The Problem

People often struggle with:
- Awkward silences at parties, dates, or gatherings
- Small talk that goes nowhere
- "What should I ask?" moments
- Breaking the ice with new people
- Deepening existing conversations

### The Solution

A home screen widget that shows one great conversation starter at a time. Tap for a new one. Save favorites. Share instantly.

**It's that simple.**

### Target User

**Primary:**
- Social but sometimes awkward
- Dating (first dates, getting to know someone)
- Networking events
- Anyone who wants to be "that person" with interesting questions

**Secondary:**
- Existing Toucan users wanting quick value between parties
- New users discovering Toucan through widget

---

## 2. Core Features

### 2.1 The Widget

**Format:** Small, Medium, or Large iOS/Android widget

**Content:**
```
╔════════════════════════════╗
║     🦜 TOUCAN STARTER      ║
║                            ║
║  "If you could have        ║
║   dinner with anyone       ║
║   living or dead, who      ║
║   would it be?"            ║
║                            ║
║         [↻ Refresh]        ║
╚════════════════════════════╝
```

**Interaction:**
- **Tap widget** → Opens app to full question view
- **Tap refresh icon** → Get new question (consumes 1 refresh)
- **Long press** (iOS) → Quick actions (Refresh, Share, Favorite)

**Widget Sizes:**

**Small Widget:**
- Shows truncated question
- Refresh icon
- Tap to open app

**Medium Widget:**
- Full question text (up to 3 lines)
- Refresh button
- Category badge (optional)

**Large Widget:**
- Question + category
- 3 quick action buttons (Refresh, Share, Favorite)
- Mini streak counter

### 2.2 Refresh System

**Problem:** Can't let users spam refresh endlessly (would trivialize content)

**Solution: Daily Refreshes**
- Users get 10 refreshes per day
- Resets at midnight local time
- Premium: Unlimited refreshes

**Why 10?**
- Enough for legitimate use (trying to find right question)
- Not so many that it feels unlimited
- Creates scarcity → value
- Encourages thoughtful use

**Widget Shows:**
```
╔════════════════════════════╗
║     🦜 TOUCAN STARTER      ║
║                            ║
║  "What's the most          ║
║   interesting place        ║
║   you've ever been?"       ║
║                            ║
║    [↻ Refresh] (7 left)    ║
╚════════════════════════════╝
```

### 2.3 In-App Experience

**Main Screen:**

```
╔════════════════════════════╗
║  TOUCAN STARTER            ║
║                            ║
║  ⚡ 7 refreshes left today  ║
║                            ║
║  ━━━━━━━━━━━━━━━━━━━━━━  ║
║                            ║
║  "What's the most          ║
║   interesting place        ║
║   you've ever been?"       ║
║                            ║
║  🏷️ Travel & Adventure     ║
║                            ║
║  ━━━━━━━━━━━━━━━━━━━━━━  ║
║                            ║
║  [↻ New Question]          ║
║  [⭐ Save to Favorites]    ║
║  [↗️ Share]                ║
║                            ║
║  ━━━━━━━━━━━━━━━━━━━━━━  ║
║                            ║
║  → Browse by Category      ║
║  → View Favorites          ║
║  → Upgrade to Premium      ║
╚════════════════════════════╝
```

**Features:**

1. **Current Question** - Big, readable, swipeable
2. **Refresh** - Get new random question (uses daily allowance)
3. **Favorite** - Save to personal collection
4. **Share** - Send to Messages, social media, etc.
5. **Browse Categories** - Explore by theme
6. **Favorites List** - Your saved questions

### 2.4 Question Categories

**Categories:**

| Category | Description | Example |
|----------|-------------|---------|
| 🔥 **Icebreakers** | First meeting, breaking the ice | "What's your go-to karaoke song?" |
| 💭 **Deep Talk** | Meaningful conversations | "What's a belief you used to hold but changed?" |
| 🎉 **Party Mode** | Fun, lighthearted | "What's your most embarrassing moment?" |
| ❤️ **Date Night** | Romantic, getting to know you | "What's your love language?" |
| 🧠 **Would You Rather** | Dilemma questions | "Would you rather be able to fly or be invisible?" |
| 🌍 **Travel & Adventure** | Experiences, dreams | "What's on your bucket list?" |
| 🎭 **This or That** | Quick preference games | "Coffee or tea? Morning or night? Beach or mountains?" |
| 🤔 **Hot Takes** | Opinions, debates | "Pineapple on pizza: yes or no?" |
| 💼 **Networking** | Professional conversations | "What project are you most proud of?" |
| 👥 **Friend Group** | Questions for your crew | "What's your unpopular opinion?" |

**Content Mix:**
- 40% Icebreakers (universal, safe)
- 20% Deep Talk
- 15% Party Mode
- 10% Date Night
- 15% Other categories

### 2.5 Sharing

**Share Formats:**

**Text:**
```
"If you could have dinner with anyone living or dead, who would it be?"

🦜 From Toucan Starter
[Download Toucan] → [link]
```

**Image (auto-generated):**
```
╔════════════════════════════╗
║                            ║
║   "If you could have       ║
║    dinner with anyone      ║
║    living or dead, who     ║
║    would it be?"           ║
║                            ║
║   🦜 Toucan Starter        ║
╚════════════════════════════╝
```

**Share Destinations:**
- Messages
- Instagram Stories (formatted card)
- Twitter/X
- Facebook
- Copy to clipboard

**Virality Potential:**
- Every share includes Toucan branding
- Natural conversation starter → natural shares
- "Where'd you get that question?" → "This app called Toucan"

---

## 3. Technical Implementation

### 3.1 Architecture

**KMP Shared:**
- Domain models (Question, Category)
- Repository (question loading, favorites)
- Business logic (refresh counting, randomization)

**Platform-Specific:**
- **iOS:** WidgetKit (SwiftUI)
- **Android:** Glance API (Jetpack Compose for Glance)

### 3.2 Domain Models

```kotlin
// Shared KMP code
data class StarterQuestion(
    val id: String,
    val text: String,
    val category: QuestionCategory,
    val tags: List<String> = emptyList()
)

enum class QuestionCategory {
    ICEBREAKERS,
    DEEP_TALK,
    PARTY_MODE,
    DATE_NIGHT,
    WOULD_YOU_RATHER,
    TRAVEL_ADVENTURE,
    THIS_OR_THAT,
    HOT_TAKES,
    NETWORKING,
    FRIEND_GROUP
}

data class StarterState(
    val currentQuestion: StarterQuestion,
    val refreshesRemaining: Int,
    val lastRefreshDate: LocalDate,
    val favorites: List<StarterQuestion>
)

interface StarterRepository {
    suspend fun getRandomQuestion(): StarterQuestion
    suspend fun getRandomQuestion(category: QuestionCategory): StarterQuestion
    suspend fun getAllQuestions(): List<StarterQuestion>
    suspend fun getQuestionsByCategory(category: QuestionCategory): List<StarterQuestion>
    suspend fun getFavorites(): List<StarterQuestion>
    suspend fun toggleFavorite(questionId: String)

    // Refresh management
    suspend fun getRemainingRefreshes(): Int
    suspend fun useRefresh(): Boolean // Returns false if none left
    suspend fun resetDailyRefreshes() // Called at midnight
}
```

### 3.3 Widget Implementation

**iOS (WidgetKit):**

```swift
// WidgetKit entry
struct ToucanStarterWidget: Widget {
    let kind: String = "ToucanStarterWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: Provider()) { entry in
            ToucanStarterWidgetView(entry: entry)
        }
        .configurationDisplayName("Toucan Starter")
        .description("Never run out of conversation starters")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
    }
}

// Entry provider
struct Provider: TimelineProvider {
    func getTimeline(in context: Context, completion: @escaping (Timeline<Entry>) -> ()) {
        // Fetch current question from shared KMP repository
        let question = StarterRepository.shared.getCurrentQuestion()
        let entry = StarterEntry(date: Date(), question: question, refreshesLeft: refreshCount)

        // Update every hour or when user taps refresh
        let timeline = Timeline(entries: [entry], policy: .after(Date().addingTimeInterval(3600)))
        completion(timeline)
    }
}

// Widget view
struct ToucanStarterWidgetView: View {
    var entry: Provider.Entry

    var body: some View {
        ZStack {
            Color("ToucanCream")

            VStack {
                Text("🦜 TOUCAN STARTER")
                    .font(.caption)
                    .fontWeight(.bold)

                Spacer()

                Text(entry.question.text)
                    .font(.body)
                    .multilineTextAlignment(.center)
                    .padding()

                Spacer()

                HStack {
                    Image(systemName: "arrow.clockwise")
                    Text("(\(entry.refreshesLeft) left)")
                        .font(.caption2)
                }
            }
        }
        .widgetURL(URL(string: "toucan://starter")!)
    }
}
```

**Android (Glance):**

```kotlin
// Glance widget
class ToucanStarterWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            ToucanStarterWidgetContent()
        }
    }
}

@Composable
fun ToucanStarterWidgetContent() {
    val repository = remember { StarterRepository() }
    val state by repository.getCurrentState().collectAsState()

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E1))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🦜 TOUCAN STARTER",
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = state.currentQuestion.text,
            style = TextStyle(fontSize = 16.sp),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Button(
            text = "↻ Refresh (${state.refreshesRemaining} left)",
            onClick = actionRunCallback<RefreshQuestionAction>()
        )
    }
}

// Action handler
class RefreshQuestionAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val repository = StarterRepository()
        if (repository.useRefresh()) {
            // Refresh widget
            ToucanStarterWidget().update(context, glanceId)
        } else {
            // Show toast: "No refreshes left today"
        }
    }
}
```

### 3.4 Data Storage

**Shared Preferences / UserDefaults:**
- Current question ID
- Refreshes remaining today
- Last refresh date
- Favorites list (IDs)

**JSON Decks:**
```json
{
  "category": "icebreakers",
  "questions": [
    {
      "id": "ice_001",
      "text": "If you could have dinner with anyone living or dead, who would it be?",
      "tags": ["classic", "safe", "universal"]
    },
    {
      "id": "ice_002",
      "text": "What's your go-to karaoke song?",
      "tags": ["fun", "music", "party"]
    }
  ]
}
```

**Total Content Goal:** 500+ questions across all categories

### 3.5 Widget Update Strategy

**iOS:**
- Timeline updates every hour
- User can manually refresh (uses daily allowance)
- Widget Extension runs independently

**Android:**
- Update on user interaction (refresh button)
- Periodic update every 6 hours
- WorkManager for daily refresh reset

**Shared Logic:**
- KMP handles question randomization
- KMP enforces refresh limits
- Native code just displays and triggers updates

---

## 4. User Experience

### 4.1 Onboarding

**First Launch:**

```
Screen 1: Welcome
━━━━━━━━━━━━━━━━━━━━━━
     [Toucan illustration]

  Toucan Starter

  Never run out of things to say.
  Get interesting conversation
  starters right on your home screen.

     [Continue]
━━━━━━━━━━━━━━━━━━━━━━

Screen 2: How It Works
━━━━━━━━━━━━━━━━━━━━━━
  1. Add widget to home screen
  2. Get a great question
  3. Tap to refresh anytime
  4. Save your favorites

     [Add Widget Now]
     [Skip - Explore in App]
━━━━━━━━━━━━━━━━━━━━━━

Screen 3: First Question
━━━━━━━━━━━━━━━━━━━━━━
  Here's your first starter:

  "What's something you're
   looking forward to?"

  [↻ Try Another] [⭐ Favorite]

  You have 10 refreshes today.
  Use them to find the perfect
  question for any moment.
━━━━━━━━━━━━━━━━━━━━━━
```

### 4.2 Widget Installation Flow

**iOS:**
```
In-app tutorial:
1. Long press home screen
2. Tap "+" in corner
3. Search "Toucan"
4. Select "Toucan Starter"
5. Choose size
6. Add to home screen

[Show animated GIF of process]
[Jump to Settings to Add Widget]
```

**Android:**
```
In-app tutorial:
1. Long press home screen
2. Tap "Widgets"
3. Find "Toucan Starter"
4. Drag to home screen
5. Resize as desired

[Show animated GIF of process]
```

### 4.3 Daily Usage Pattern

**Morning:**
- User wakes up, sees widget on home screen
- New question loaded overnight
- "What's your ideal morning routine?"
- Thinks about it, maybe journals, starts day mindfully

**Pre-Social Event:**
- User has first date in 1 hour
- Opens app or checks widget
- Refreshes to find good question
- "What's the best advice you've ever received?"
- Saves to favorites, has it ready

**At the Event:**
- Conversation lulls
- Pulls out phone casually
- Glances at widget (or opens app)
- "Hey, random question: what's the best advice you've ever gotten?"
- Conversation flows

**Post-Event:**
- User reflects on questions asked
- Favorites the ones that worked well
- Shares a particularly good one with friends

---

## 5. Monetization

### 5.1 Free vs Premium

**Free Forever:**
- 10 refreshes per day
- Access to all base categories (500+ questions)
- Basic sharing
- 5 favorites max

**Premium ($2.99/month or $19.99/year):**
- ✨ **Unlimited refreshes**
- 🔓 **Unlock all premium categories**
  - Advanced Deep Talk
  - Relationship Building
  - Professional Networking
  - Therapy-inspired questions
- ⭐ **Unlimited favorites**
- 🎨 **Widget themes** (colors/styles)
- 📊 **Stats** (questions used, favorites, shares)
- 🌙 **Dark mode widget**
- 📸 **Custom share cards** (branded images)

### 5.2 Upsell Points

**When user runs out of refreshes:**
```
╔════════════════════════════╗
║  No refreshes left today!  ║
║                            ║
║  Get unlimited refreshes   ║
║  with Toucan Premium       ║
║                            ║
║  [Upgrade $2.99/mo] [Later]║
╚════════════════════════════╝
```

**When user tries to favorite 6th question:**
```
╔════════════════════════════╗
║  Favorites limit reached   ║
║                            ║
║  Upgrade to save unlimited ║
║  favorites & unlock premium║
║  question categories       ║
║                            ║
║  [See Premium] [Cancel]    ║
╚════════════════════════════╝
```

**After 7 days of use:**
```
╔════════════════════════════╗
║  You've used Toucan        ║
║  Starter for a week!       ║
║                            ║
║  Unlock 300+ premium       ║
║  questions for deeper      ║
║  connections               ║
║                            ║
║  [Try Premium Free 7 Days] ║
╚════════════════════════════╝
```

### 5.3 Bundle with Party Mode

**Cross-Sell:**
- Starter users discover party modes
- Party mode users get widget value
- Single premium unlocks everything

**"Toucan Complete" Bundle:**
- All party game decks
- Toucan Reflect (if built)
- Toucan Starter Premium
- Future game modes
- **$4.99/month or $39.99/year**

---

## 6. Content Strategy

### 6.1 Question Writing Guidelines

**Characteristics of Great Questions:**
1. **Open-ended** - No yes/no answers
2. **Universal** - Most people can answer
3. **Interesting** - Makes you think
4. **Conversational** - Natural to ask aloud
5. **Brief** - 10-20 words max for widget
6. **Safe** - Won't offend or make awkward (for most categories)

**Good Examples:**
```
✓ "What's a skill you'd love to learn?"
✓ "If you could live anywhere, where would you go?"
✓ "What's the best gift you've ever received?"
✓ "What's your unpopular opinion?"
✓ "What's your favorite way to spend a rainy day?"
```

**Bad Examples:**
```
✗ "Do you like movies?" (yes/no, boring)
✗ "What are your thoughts on the socioeconomic implications of..." (too complex)
✗ "What's your deepest regret?" (too heavy for widget)
✗ "This one time I went to the store and..." (not a question)
```

### 6.2 Content Calendar

**Launch Content:**
- 500 questions across 10 categories
- 50 per category minimum

**Month 2:**
- Add 100 seasonal questions (summer activities, holiday themes)

**Month 3:**
- Premium category launch (200 advanced questions)

**Ongoing:**
- 50 new questions per month
- Community suggestions (curated)
- Seasonal/topical updates

### 6.3 Sample Questions by Category

**Icebreakers (50 examples):**
```
1. "What's your go-to karaoke song?"
2. "If you could have any superpower, what would it be?"
3. "What's the best advice you've ever received?"
4. "What's something you're looking forward to?"
5. "If you could meet anyone, who would it be?"
6. "What's your favorite childhood memory?"
7. "What's the last thing that made you laugh?"
8. "What's on your bucket list?"
9. "What's your hidden talent?"
10. "If you could time travel, where would you go?"
```

**Deep Talk:**
```
1. "What's a belief you used to hold but changed your mind about?"
2. "What does success mean to you?"
3. "What's the best decision you've ever made?"
4. "What do you think is your purpose?"
5. "What's something you're proud of that others might not know?"
```

**Would You Rather:**
```
1. "Would you rather be able to fly or be invisible?"
2. "Would you rather know how you die or when you die?"
3. "Would you rather have more time or more money?"
4. "Would you rather live without music or without movies?"
5. "Would you rather be famous or rich?"
```

**Date Night:**
```
1. "What's your love language?"
2. "What was your first impression of me?"
3. "What's your idea of a perfect date?"
4. "What's the most romantic thing someone's done for you?"
5. "What are you most passionate about?"
```

**This or That:**
```
1. "Coffee or tea? Morning person or night owl? Beach or mountains?"
2. "Books or movies? Dogs or cats? City or countryside?"
3. "Sweet or savory? Hot or cold? Summer or winter?"
4. "Texting or calling? Planner or spontaneous? Introvert or extrovert?"
5. "Netflix or going out? Cooking or ordering in? Sunrise or sunset?"
```

---

## 7. Marketing & Growth

### 7.1 Widget as Growth Engine

**Discovery:**
- Friends see widget on your phone
- "What's that question on your home screen?"
- Natural word-of-mouth

**Sharing:**
- Every shared question includes "🦜 From Toucan Starter"
- Download link in share text
- Viral loop

**Use Cases:**
- Dating apps: "Need conversation starters for dates"
- Networking: "Professionals wanting better small talk"
- Social anxiety: "Help with awkward silences"
- Mindfulness: "Daily reflection prompts"

### 7.2 Target Channels

**App Store Optimization:**
- Keywords: "conversation starters", "icebreaker questions", "date ideas"
- Widget showcase in screenshots
- Video preview of widget in action

**Social Media:**
- TikTok: "POV: You always have the perfect question"
- Instagram: Share cards with best questions
- Twitter: Daily question thread
- Reddit: r/socialskills, r/dating_advice

**Influencers:**
- Dating coaches
- Social skills YouTubers
- Productivity/self-improvement creators

**PR Angle:**
- "The widget that helps you make real connections"
- "App aims to fix small talk epidemic"
- "Solo mode in party game app"

### 7.3 Launch Strategy

**Phase 1: Soft Launch (Existing Users)**
- Announce in app update
- "New: Toucan Starter widget mode"
- Email existing user base
- Gather feedback

**Phase 2: Widget Showcase**
- Update app store listings with widget screenshots
- Create tutorial videos
- Press release about widget innovation

**Phase 3: Growth Push**
- Social media campaign
- Influencer partnerships
- Paid ads targeting "date night ideas", "conversation starters"

---

## 8. Success Metrics

### 8.1 Key Performance Indicators

**Adoption:**
- **Widget Install Rate:** 40%+ of app users add widget
- **Daily Active Users:** 50%+ check widget/app daily
- **Refresh Usage:** Average 5 refreshes per day

**Engagement:**
- **Favorites:** 30%+ users save favorites
- **Shares:** Average 2 shares per user per month
- **Category Exploration:** Users browse 3+ categories

**Monetization:**
- **Free-to-Premium Conversion:** 8-12% (higher than Reflect due to clear value: unlimited refreshes)
- **Paid User Retention:** 90%+ month-over-month

**Virality:**
- **K-factor:** 0.3+ (30% of users bring in new user via shares)
- **Share-to-Install:** 10% of shares result in install

### 8.2 Analytics Events

```
- starter_widget_added
- starter_question_viewed (source: widget or app)
- starter_question_refreshed
- starter_question_favorited
- starter_question_shared (destination)
- starter_category_browsed
- starter_refresh_limit_hit
- starter_premium_upsell_viewed
- starter_premium_purchased
```

---

## 9. Development Roadmap

### Phase 1: MVP (4 weeks)

**Features:**
- Core KMP domain layer
- 500 questions across 10 categories
- Basic app UI (current question, refresh, categories)
- Daily refresh limit (10/day)
- Favorites (5 max free)

**Deliverables:**
- Domain models & repository
- JSON question decks
- App screens (Home, Browse, Favorites)
- ViewModel & state management

**No Widget Yet** - Validate concept in-app first

### Phase 2: Widget Launch (3 weeks)

**iOS Widget:**
- Small, Medium, Large variants
- WidgetKit implementation
- Timeline provider
- Deep linking

**Android Widget:**
- Glance API implementation
- Small, Medium sizes
- Action handling

**Deliverables:**
- Native widget code
- Widget configuration screens
- Installation tutorial
- Widget update logic

### Phase 3: Premium (2 weeks)

**Features:**
- Unlimited refreshes
- Premium categories
- Unlimited favorites
- Widget themes

**Deliverables:**
- IAP integration (already exists in app)
- Premium gating
- Upsell screens
- Premium question content (200 questions)

### Phase 4: Polish (2 weeks)

**Features:**
- Share card generation (branded images)
- Stats dashboard
- Notification reminders (optional)
- Dark mode widget

---

## 10. Technical Considerations

### 10.1 Widget Data Sync

**Challenge:** Widget runs separately from app

**Solution:**
- Shared App Group (iOS) / Shared Preferences (Android)
- Lightweight SQLite database
- Background refresh limits (iOS: ~15 min, Android: more flexible)

**Data Flow:**
```
App updates question
   ↓
Write to shared storage
   ↓
Trigger widget refresh
   ↓
Widget reads shared storage
   ↓
Display updated question
```

### 10.2 Refresh Limit Enforcement

**Local Enforcement:**
- Store refresh count in shared storage
- Store last reset date
- Check on every refresh attempt
- Reset at midnight local time

**Background Job:**
- iOS: Background App Refresh
- Android: WorkManager daily task
- Resets counter to 10 at midnight

### 10.3 Question Randomization

**Strategy:**
- Maintain "seen" list in storage
- When refreshing, pick from unseen pool
- Once all seen, reset list
- Ensure variety (don't repeat category consecutively)

**Algorithm:**
```kotlin
fun getRandomQuestion(excludeCategories: List<QuestionCategory> = emptyList()): StarterQuestion {
    val unseenQuestions = allQuestions.filter {
        !seenQuestions.contains(it.id) &&
        !excludeCategories.contains(it.category)
    }

    if (unseenQuestions.isEmpty()) {
        seenQuestions.clear() // Reset
        return getRandomQuestion(excludeCategories)
    }

    return unseenQuestions.random().also {
        seenQuestions.add(it.id)
    }
}
```

### 10.4 Platform Limitations

**iOS Widget Constraints:**
- No real-time updates (timeline-based)
- Limited background refresh
- ~15 minute minimum update interval
- No scrolling content

**Android Widget Constraints:**
- Battery optimization affects updates
- Different launchers, different capabilities
- Glance API still maturing

**Mitigation:**
- Set user expectations ("Updates may take a few minutes")
- Manual refresh always available in-app
- Cache multiple questions for offline use

---

## 11. Future Enhancements

### 11.1 Smart Questions (AI)

**Concept:** Learn user preferences

**Features:**
- Track which questions get favorited
- Track which categories browsed most
- Suggest relevant questions
- "Based on your favorites, try this..."

### 11.2 Contextual Questions

**Concept:** Right question, right time

**Features:**
- Time-based (morning questions vs evening)
- Location-based (coffee shop → ask someone nearby)
- Calendar integration (date night → romantic questions)
- Contact-based (texting someone → suggest question to ask)

### 11.3 Social Features

**Concept:** Collaborative question exchange

**Features:**
- "Question of the Day" - everyone gets same one
- Compare answers with friends
- Submit your own questions (moderated)
- Vote on best community questions

### 11.4 Gamification

**Light Touch:**
- "Asked 100 questions" badge
- "Asked from all categories" achievement
- Streaks for daily widget checks
- Share count milestones

**Not Heavy:** Keep it simple, avoid toxicity

---

## 12. Conclusion

**Toucan Starter** is the simplest possible solo mode for Toucan - a widget that puts great conversation starters on your home screen.

**Why It Works:**
1. **Widget-first** - Always visible, always accessible
2. **Simple** - One question, tap to refresh, done
3. **Useful** - Solves real problem (awkward silences)
4. **Viral** - People ask "where'd you get that question?"
5. **Monetizable** - Clear value prop (unlimited refreshes)
6. **Quick to build** - 4 weeks to MVP, 3 weeks to widget

**Success Looks Like:**
- 40%+ widget install rate
- 50%+ daily active users
- 10%+ free-to-premium conversion
- High share rate (viral growth)

**Next Steps:**
1. Approve design
2. Write 500 questions
3. Build MVP (4 weeks)
4. Beta test with users
5. Ship widget (3 weeks)
6. Launch premium (2 weeks)
7. Iterate based on data

---

**The conversation starter they didn't know they needed.** 🦜

*Simple, useful, always there when you need it.*
