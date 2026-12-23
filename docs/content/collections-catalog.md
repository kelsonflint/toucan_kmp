# Collections catalog

Generated from `DeckRepository` and the deck JSON files on 2026-12-20. Counts are real prompt counts.
Free collections are open to everyone. **Premium** collections need the one-time premium unlock
(Android now sells premium through Google Play; installs from before that change keep premium. See [../iap/android-billing-setup.md](../iap/android-billing-setup.md).)

Wording rule for Party decks: the group-game consequence is a generic **penalty**. No alcohol words.

## It Takes Tou

### Getting Started (`itt_getting_started`): Free, Connection Journey (unlocks in order)

| Deck | Id | Prompts |
|---|---|---|
| The Basics | `the_basics` | 40 |
| Getting Closer | `getting_closer` | 50 |
| Deep Dive | `deep_dive` | 50 |

### Perspective (`itt_perspective`): Free, Connection Journey (unlocks in order)

| Deck | Id | Prompts |
|---|---|---|
| Stardust | `stardust` | 50 |
| New Horizons | `new_horizons` | 50 |
| Infinite | `infinite` | 50 |

### Couples (`itt_couples`): Premium, Connection Journey (unlocks in order)

| Deck | Id | Prompts |
|---|---|---|
| Date Night | `date_night` | 50 |
| Heart to Heart | `heart_to_heart` | 50 |
| Relationship Check-In | `relationship_check_in` | 50 |
| Intimacy | `spicy` | 50 |

### Self-Discovery (`itt_growth`): Premium, Connection Journey (unlocks in order)

| Deck | Id | Prompts |
|---|---|---|
| Life Lessons | `life_lessons` | 50 |
| Dreams & Goals | `dreams_goals` | 50 |
| Gratitude & Presence | `gratitude` | 50 |

### Friends & Groups (`itt_friends_groups`): Premium, Connection Journey (unlocks in order)

| Deck | Id | Prompts |
|---|---|---|
| Hot Takes | `hot_takes` | 50 |
| Never Have I Ever | `never_have_i_ever` | 50 |
| Friendship Check-In | `friendship_check_in` | 50 |

## Act Tou

### Essentials (`charades_essentials`): Free

| Deck | Id | Prompts |
|---|---|---|
| Movies | `movies` | 200 |
| Actions | `actions` | 196 |
| Animals | `animals` | 232 |

### Pop Culture (`charades_pop_culture`): Premium

| Deck | Id | Prompts |
|---|---|---|
| Celebrities | `celebrities` | 200 |
| TV Shows | `tv_shows` | 243 |
| Music Artists | `music_artists` | 233 |

### Fandom (`charades_fandom`): Free

| Deck | Id | Prompts |
|---|---|---|
| Superheroes & Villains | `superheroes_villains` | 145 |
| Video Games | `video_games` | 182 |
| Cartoon Characters | `cartoon_characters` | 229 |

### Themed Nights (`charades_themed`): Premium

| Deck | Id | Prompts |
|---|---|---|
| Food | `food` | 224 |
| Girls Night | `girls_night` | 246 |

## Toucan Party

### Party Essentials (`party_essentials`): Free

| Deck | Id | Prompts |
|---|---|---|
| Get Started | `get_started` | 40 |
| Icebreakers | `icebreakers` | 25 |
| Silly Challenges | `silly_challenges` | 30 |
| Minigames Madness | `minigames_madness` | 31 |

### Throwback Nights (`party_throwback`): Free

| Deck | Id | Prompts |
|---|---|---|
| 80s Vibes | `80s_vibes` | 59 |
| 90s Kids | `90s_kids` | 59 |
| Y2K Era | `y2k_era` | 57 |

### Holidays & Gatherings (`party_occasions`): Free

| Deck | Id | Prompts |
|---|---|---|
| Halloween | `halloween` | 34 |
| New Year's Eve | `new_years_eve` | 28 |
| St. Patrick's Day | `st_patricks_day` | 27 |
| Dinner Party | `dinner_party` | 83 |

### Bar Games (`party_bar_games`): Free

Games to play at a bar or pub table. The content never mentions drinking (same rule as every Party
deck, see `CLAUDE.md`); only the venue theme is "bar".

| Deck | ID | Prompts |
|---|---|---|
| Table Tricks | `bar_table_tricks` | 30 |
| Quiz Night | `bar_quiz_rounds` | 30 |

### Spicy Party (`party_spicy`): Premium

| Deck | Id | Prompts |
|---|---|---|
| Flirty Fun | `party_spicy_flirty` | 28 |
| Confessions | `party_spicy_confessions` | 35 |
| Daring | `party_spicy_dares` | 26 |

### Advanced Party (`party_advanced`): Premium, hidden from menus

| Deck | Id | Prompts |
|---|---|---|
| Spotlight & Challenge | `spotlight_challenge` | 25 |
| Wild Card: Missions | `wild_card_missions` | 25 |

## Known issues

- **Unregistered decks:** `it_takes_tou_premium/` (`building_trust`, `passion_intimacy`, `vulnerability_growth`) is not referenced by any collection.
- **Unlock list:** `UnlockRepository.ALL_COLLECTION_IDS` omits `itt_perspective` (free, so harmless) and was missing `party_spicy` until now.
- **Gating is UI-only:** a deck id can be loaded directly; locked collections are enforced by the deck-selection screen.
