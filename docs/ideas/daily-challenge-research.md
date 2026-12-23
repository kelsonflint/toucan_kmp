# Daily Challenge: research and recommendation

Status: research only, nothing implemented. Written 2026-12-20.
Constraint from the owner: **no network, no backend**; everything per-device and offline.

## Executive summary

1. A daily game needs no backend. The player's device turns today's calendar date into a day number, and that number picks the content. Wordle's original did this in client-side JavaScript.
2. Use a **date-indexed pool plus a seeded shuffle** (hybrid), implemented as one small pure function in `commonMain` with our own explicit PRNG. Do not use `kotlin.random.Random(seed)` or `hashCode()` for anything that must match across devices.
3. Prototype **"Toucan of the Day"** first: one prompt or question per day, drawn from decks the app already ships. It needs no new puzzle design and has the most content runway.
4. Share a short spoiler-free text via the native share sheet. "Competing" means comparing results in a group chat, plus an optional same-WiFi round that reuses the existing host/join layer later.
5. Accept that streaks and results are unverifiable and lost on reinstall. That is fine for a party game.

## 1. How Wordle and similar games avoid a per-day server call

**Original Wordle.** It ran entirely as client-side JavaScript ([Wikipedia: Wordle](https://en.wikipedia.org/wiki/Wordle)). That article says Wardle cut an initial ~13,000-word list to ~2,000 familiar answers, which is roughly five years of daily puzzles. One blog describes the lookup as a hardcoded, pre-ordered answer list indexed by days since a fixed epoch date, with June 19, 2021 as puzzle #0 ([dinogame.gg](https://dinogame.gg/blog/how-wordle-algorithm-works/)). That blog is the only source I found for the epoch and the "local midnight" rollover, and it promotes a competing clone, so treat both as **unverified**. The mechanism is still the simple, standard one: index = (today − epoch) in days.

**After the NYT acquisition.** The NYT bought Wordle on January 31, 2022 and moved it to its own site on February 10, 2022. Some players lost streaks in the move. The NYT removed some words from the list, which left cached old copies out of sync with the live game ([Wikipedia: Wordle](https://en.wikipedia.org/wiki/Wordle)). The same blog claims answers are now served from NYT servers and an editor can swap them for current events. That claim is uncited, so it is **unverified**.

**Other daily games.** I found no solid primary sources describing how Connections, Spelling Bee, Heardle, Worldle or Quordle are implemented, so I will not claim specifics. What I can say: NYT Games puzzles are editor-curated ([Wikipedia: NYT Games](https://en.wikipedia.org/wiki/The_New_York_Times_Games)), which implies they are authored ahead of time and fetched. A small indie example ([DEV: Picking daily words without a server](https://dev.to/dilippanicker/picking-daily-words-without-a-server-2al0)) uses the **UTC date** as a day number, seeds a mulberry32 PRNG with it, and draws words from a bundled list of 2,315 entries.

**Pattern summary.**

| Style | Preloaded | Generated | Fetched |
|---|---|---|---|
| Original Wordle-style | ordered answer list | no | no |
| Indie seeded | word list | seed = day number | no |
| Editor-curated (NYT) | no (likely) | no | per-day puzzle |

## 2. Technical options

### Date and timezone rules (apply to every option)

- **Local date vs UTC.** UTC gives the same puzzle for everyone at the same instant, but the puzzle flips at an odd local hour (for example 7pm US Eastern in winter). The local calendar date flips at the player's midnight, which feels natural. Two friends in different timezones may briefly see different "today" puzzles, which matters little for a party game.
- **Recommendation: use the local calendar date**, converted to a day number from year/month/day only. Two phones that show the same date on the calendar will agree on the puzzle, whatever their timezone or locale. Share text includes the puzzle number so people can tell when they are comparing different days.
- **Travellers** and timezone changes can make "today" jump forward or back a day. A midnight shift is acceptable. Never trust "elapsed 24 hours" logic; key everything on the date.
- **Clock tampering.** Changing the device date unlocks future or past puzzles and lets people replay. For a no-stakes party game, ignore it. Optionally refuse to show puzzles earlier than the app's build date.
- **Date maths.** `gradle/libs.versions.toml` has no kotlinx-datetime. Either add it, or write a small civil-date-to-epoch-day function (days from civil, about 10 lines) and get only year/month/day from a tiny `expect fun todayLocalDate()`. I recommend the second option: pure, testable, no new dependency. `util/TimeUtils.kt` already uses the same `expect` pattern.

### PRNG choice

Kotlin's documentation promises that the same seed gives the same sequence only **within one version of the Kotlin runtime**. It does not promise the same results after a Kotlin upgrade, and says nothing about equality across platforms ([Kotlin docs: Random](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.random/-random.html)). A Kotlin or Compose upgrade could therefore silently change the puzzle for some players and not others, which breaks "everyone gets the same puzzle". `hashCode()` is also a poor basis: `String.hashCode()` is specified on the JVM, but I would not rely on it staying stable across Kotlin/Native and future versions, and object hashes are not stable at all. Implement a tiny explicit generator (SplitMix32/64, xorshift or mulberry32) with fixed-width `Int`/`Long` arithmetic and pin it with golden-value tests. This is what the indie example above does ([DEV](https://dev.to/dilippanicker/picking-daily-words-without-a-server-2al0)).

### Comparison

| Option | How it works | Pros | Cons | When the pool runs out |
|---|---|---|---|---|
| (a) Date-indexed preloaded pool | `pool[dayNumber % size]` | Dead simple; every puzzle hand-checked | Needs ~365 items/yr; updates must ship to extend it | Cycle (repeat) |
| (b) Seeded procedural generation | seed = day number, generate puzzle | Unlimited runway; no content authoring | Needs a good generator and a quality bar; PRNG must be identical on both platforms | Never runs out |
| (c) Hybrid: pool plus seeded shuffle | Deterministic shuffle per cycle; optionally seeded variation of templates | Fresh-feeling repeats; content stays curated | Slightly more code | Reshuffle each cycle (see §6) |
| (d) Optional remote config | Fetch extra puzzles when online | Fresh content without a release | **Breaks the no-network rule**; needs hosting and privacy review | Falls back to (a)/(c) |

Recommendation: **(c)**. Treat (d) as a possible later enhancement that the game must never depend on.

## 3. Sharing results without a backend

**Share pattern.** Wordle's share text is a header with puzzle number and score (the Wikipedia page shows "Wordle 196 4/6") followed by a grid of coloured squares that reveals your guesses' pattern, not the answer ([Wikipedia: Wordle](https://en.wikipedia.org/wiki/Wordle)). The design principle is: **short, pasteable anywhere, spoiler-free, comparable at a glance**.

**Android** (`actual` in `androidMain`): build an `Intent` with `ACTION_SEND`, put the text in `EXTRA_TEXT`, set the type to `text/plain`, and wrap it with `Intent.createChooser` ([Android docs](https://developer.android.com/training/sharing/send)). The Android docs page does not cover `ShareCompat`, which is an androidx convenience wrapper; I did not verify its details here. The call needs an Android `Context`; check how the repo's existing `actual`s obtain one.

**iOS** (`actual` in `iosMain`): present a `UIActivityViewController` with the string as an activity item ([Apple docs](https://developer.apple.com/documentation/uikit/uiactivityviewcontroller)). Apple's page did not render for me, so details such as iPad popover anchoring are **unverified**; check them when implementing.

**Shape:** `expect fun shareText(text: String)` in `commonMain`, mirroring the existing `expect` helpers (`KeepScreenOn`, haptics).

**Local stats.** The app already uses `russhwolf` multiplatform-settings in `SettingsRepository`. Store a small set of keys (see §5). Streak edge-case checklist:

- [ ] Played yesterday and today: streak +1. Skipped a day: reset to 1.
- [ ] Same-day replay does not increment the streak or overwrite the result.
- [ ] Clock moved backwards: do not decrease the streak; ignore results dated earlier than `lastPlayedDay`.
- [ ] Clock moved far forward: accept it, or cap at the build date (see above).
- [ ] Timezone change mid-day: key on stored day numbers, not timestamps.
- [ ] Reinstall or new phone loses the streak. Android backup and iOS iCloud backup may restore settings; **unverified** for multiplatform-settings. Say so in the UI rather than promise persistence.
- [ ] Corrupt or missing values fall back to zeros.

## 4. "Competing" without a backend

| Option | How | Verification | Effort |
|---|---|---|---|
| (i) Group-chat comparison | Share text, friends compare | Honour system | Free; ships with sharing |
| (ii) Pass-and-play | Same puzzle, one phone, players take turns | Players are in the room | Low |
| (iii) Same-WiFi head-to-head | Host and joiners get the same puzzle; scores collected at the host | Host sees results at the same moment | Medium |
| (iv) Short-code challenge | Encode puzzle id + score (+ checksum) in a short string friends paste in | Not verifiable | Low-medium |

**Mapping (iii) onto the existing architecture.** Per `docs/architecture/multiplayer.md`, the host runs a `MultiplayerGameEngine` driving a `GameModeHandler` (`onStart`, `onAction`, `isGameOver`, `getCurrentState`) and broadcasts `GameState` as `prompt_sync` messages; joiners send `player_action`. A daily-challenge handler would:

- `onStart()` returns a `GameState` whose `metadata` carries the day number and puzzle id (all devices could compute it themselves, but the host's value avoids date-boundary disagreement).
- `onAction(playerId, "answer", data)` records each player's answer or score, and returns new state when all have answered.
- `isGameOver()` becomes true once everyone has answered; the final state's `metadata` carries a leaderboard.

This reuses lobby, reconnect and heartbeat code, but inherits the same-WiFi and host-is-the-server limits documented there, and the open reliability issues the owner mentioned. Do it **after** multiplayer reliability work, not before.

**Cheating.** Without a server nothing can be verified: scores can be edited, clocks changed, and short codes forged. Do not build leaderboards or rewards that imply otherwise. For (iv), a checksum only catches typos, not fraud; say so honestly if used.

## 5. Candidate games and recommended MVP

| # | Candidate | Effort | Content needed | Share format | Replay | Risk |
|---|---|---|---|---|---|---|
| 1 | **Toucan of the Day**: one prompt/question/dare from existing decks | Low | Already shipped (counts below) | "Toucan of the Day #412 🦜 + category emoji + a one-tap reaction" | Daily | Low: little to "win", so weaker sharing hook |
| 2 | Daily trivia (5 questions) | Medium | Existing trivia JSON: 90 questions today (hidden mode); far more needed | `🟩🟥🟩🟩🟥 3/5` | Daily; good scoring | Content authoring; trivia deck is prototype/hidden |
| 3 | Daily Act Tou charade | Low | Existing charades decks | "Act Tou #412: got it in 2 tries" | Needs two people; sensor bug on Android | Depends on the Android sensor fix |
| 4 | Daily word/emoji puzzle | High | New puzzle design plus word lists | Wordle-like grid | Strong | Most design and balancing work |
| 5 | Daily Would You Rather with group tally | Low | 50 existing "would you rather" prompts | `A` or `B` plus group tally by pasted codes | Daily | Tally needs the manual code exchange (iv) |
| 6 | Funny Birds prompt of the day | Low-medium | New prompt list | Best answer as text | Needs several writers | Multiplayer-only mode; requires a group |

**Deck counts** (my count of `"text"`/`"question"` entries in the shipped JSON, which may include non-prompt fields): Talk About It about 150 prompts (50 each in hot_takes, philosophy, would_you_rather); Toucan Party about 145; trivia 90 questions. These can cover a year only when combined, and the Party decks need review (see below).

**Recommendation: prototype #1, Toucan of the Day.** It reuses finished content and fits the brand. It exercises every shared part (date function, storage, share sheet, streaks) with almost no puzzle design, so it de-risks the harder candidates, which can slot into the same plumbing later. It also stays clear of the hidden/prototype modes. The honest weakness is that it is a ritual rather than a puzzle; add a tiny hook later (rate it, guess the group's majority, or "did you do it?") if the owner wants more game.

**Content caveat.** Repo notes say drinking content was toned down and hidden in Toucan Party. The daily pool must use an explicit allow-list of decks (not "everything in toucan_party") so nothing that jeopardises App Store review slips in.

### Minimal-viable design

- **Data model** (`domain/daily/`):
  - `DailyEntry(id: String, deckId: String, text: String)`
  - `DailyResult(dayNumber: Int, entryId: String, reaction: Int?)`
  - `DailyStats(currentStreak: Int, bestStreak: Int, lastPlayedDay: Int, played: Int)`
- **Pure function** in `commonMain`, no platform calls, and the only place date-to-puzzle logic lives.
- **Storage keys** (via the existing `Settings`): `daily_last_played_day`, `daily_current_streak`, `daily_best_streak`, `daily_total_played`, `daily_result_<dayNumber>` (store only the last few).
- **UI entry point:** a card at the top of the home screen. It is not a `GameMode` enum entry initially, so it needs no menu, multiplayer or deck-selection plumbing; revisit if it grows.
- **Share text example:**

```
Toucan of the Day #412 🦜
Today's pick: Talk About It 💬
Played ✅  Streak 🔥 5
```

### Sketch (not compiled)

```kotlin
// SKETCH ONLY - not compiled. commonMain, pure, unit-testable.
object DailyPicker {
    // Fixed forever once shipped. Changing it changes every player's puzzle.
    const val EPOCH_DAY = 20_000 // placeholder: pick and freeze before release

    /** Days since 1970-01-01 for a civil date; same maths on every platform. */
    fun epochDay(year: Int, month: Int, day: Int): Int { /* days-from-civil algorithm */ TODO() }

    fun dayNumber(year: Int, month: Int, day: Int) = epochDay(year, month, day) - EPOCH_DAY

    /** Explicit PRNG; never kotlin.random.Random(seed) or hashCode(). */
    private class SplitMix64(var s: Long) {
        fun next(): Long {
            s += -7046029254386353131L
            var z = s
            z = (z xor (z ushr 30)) * -4658895280553007687L
            z = (z xor (z ushr 27)) * -7723592293110705685L
            return z xor (z ushr 31)
        }
    }

    /** Cycle k uses a different, but fixed, shuffle of the pool. */
    fun entryFor(dayNumber: Int, pool: List<DailyEntry>): DailyEntry {
        require(dayNumber >= 0 && pool.isNotEmpty())
        val cycle = dayNumber / pool.size
        val slot = dayNumber % pool.size
        val order = pool.indices.toMutableList()
        val rng = SplitMix64(cycle.toLong() * 0x9E3779B1L + 12345)
        for (i in order.lastIndex downTo 1) {          // Fisher-Yates
            val j = ((rng.next() ushr 1) % (i + 1)).toInt()
            order[i] = order[j].also { order[j] = order[i] }
        }
        return pool[order[slot]]
    }
}
```

Notes: the pool must be sorted by a stable key (for example `id`) before use, so deck-file ordering cannot change results. Adding or removing entries reshuffles everything, so **never edit a shipped pool in place**; version it (`pool_v1`) and only append in a new cycle scheme.

### Test plan

1. **Golden values:** SplitMix output for fixed seeds, and `entryFor` for fixed days against a frozen test pool. These fail loudly if anyone changes the algorithm.
2. **Timezone and locale independence:** call `dayNumber(2027, 3, 14)` under several simulated device timezones and locales (the function takes plain y/m/d, so the test passes the same triple that two phones would show) and assert identical entries. Add a test that the `todayLocalDate()` wrapper derives y/m/d from the *injected* clock and timezone, not from the host default.
3. **Boundaries:** month ends, leap day (2028-02-29), year change, DST transition dates, day number 0.
4. **Cycle behaviour:** every entry appears exactly once per cycle; consecutive cycles differ; no entry repeats within a cycle.
5. **Streak logic:** table-driven tests for the §3 checklist, with a fake clock and in-memory `Settings`.
6. **Cross-platform:** run the same `commonTest` on `testDebugUnitTest` and `iosSimulatorArm64Test` (both documented in the README), so any Android/iOS disagreement shows up in CI.

## 6. Content runway

- One puzzle per day is **365 (366 in leap years)** per year. The original Wordle list covered about five years ([Wikipedia](https://en.wikipedia.org/wiki/Wordle)).
- **Authoring cost for 365 items** of prompt-style content: short text, so a few hours of drafting and one pass of review. LLM-assisted drafting plus human review is reasonable for tone, brand fit and App Store safety (family-friendly, no drinking). Do not skip the human review, and check trivia answers for factual accuracy.
- A 365-item pool is ideal, but existing decks give roughly 150 + 145 prompts already; a smaller pool is workable with the cycle shuffle below. I did not review the deck contents for suitability.
- **When the pool ends:** the sketch above reshuffles each cycle with a different seed, so year two is a different order, not a replay of year one. Repeats become noticeable only in year two or later. Ship new content in app updates when convenient; old clients keep working, just with repeats.
- **Release cadence:** because `pool_v1` is frozen, new content goes into a `pool_v2` that takes effect from a fixed future day number. Clients without the update keep using v1, so two versions of the app may disagree on a given day. Accept that, or only switch pools at a cycle boundary.

## Risks and open questions

- Local date vs UTC: confirm the preference (this doc recommends local date).
- Whether a bare "prompt of the day" is engaging enough, or the owner wants a scored puzzle (#2 or #4).
- Which decks are allowed in the pool, and a content review for App Store safety.
- Backup restore behaviour of stored streaks on both OSes (unverified).
- iOS share-sheet details and Android `Context` plumbing (unverified; confirm when implementing).
- Pool-versioning policy once real users have streaks.
- Wording of the app's "no data leaves your phone" claim if a share action is added (the user shares deliberately).

## Sources

- Wikipedia, Wordle: https://en.wikipedia.org/wiki/Wordle
- dinogame.gg, How Wordle's algorithm works (unverified claims, promotional site): https://dinogame.gg/blog/how-wordle-algorithm-works/
- DEV Community, Picking daily words without a server: https://dev.to/dilippanicker/picking-daily-words-without-a-server-2al0
- Wikipedia, The New York Times Games: https://en.wikipedia.org/wiki/The_New_York_Times_Games
- Kotlin stdlib, `kotlin.random.Random`: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.random/-random.html
- Android Developers, Send simple data to other apps: https://developer.android.com/training/sharing/send
- Apple Developer, UIActivityViewController: https://developer.apple.com/documentation/uikit/uiactivityviewcontroller
- Repo: `docs/architecture/multiplayer.md`, `domain/multiplayer/GameModeHandler.kt`, `data/SettingsRepository.kt`, `domain/models/GameMode.kt`, `composeResources/files/decks/`
