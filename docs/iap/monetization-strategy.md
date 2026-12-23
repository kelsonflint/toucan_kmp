# Monetization Strategy

## Overview

Toucan uses a freemium model with promo codes as the current entry point for purchases. Future integration with in-app purchases (IAP) will follow the same content structure.

## Current Implementation

**Promo Code System:**
- Users can redeem promo codes in Settings > Purchases
- Codes unlock entire collections at once
- Collections persist across app sessions
- Already unlocked collections cannot be unlocked again

**Free Content:**
All users have access to:
- All game modes (Toucan Party, Act Tou, It Takes Tou, Toucan Talk, Toucan Trivia)
- Basic decks in each mode (~100 prompts per deck)
- Core gameplay features

## Purchasable Content Structure

### 1. Premium Collections

**What They Are:**
Curated sets of themed decks bundled together, offering more variety and content than free decks.

**Value Proposition:**
- 3-5x more prompts per deck (300-400 vs 100)
- More refined, higher-quality content
- Exclusive themes not available in free tier
- Less repetition during gameplay

**Example Premium Collections:**

**Act Tou Premium Pack** ($4.99)
- 90s Nostalgia (350 prompts)
- Anime & Gaming (350 prompts)
- Broadway Hits (300 prompts)
- Reality TV (300 prompts)

**Toucan Party: After Dark** ($2.99)
- Rated R content for 18+ audiences
- Spicier prompts and challenges
- 300+ prompts per deck

**It Takes Tou: Deep Connections** ($3.99)
- Relationship check-ins (300 prompts)
- Future planning (300 prompts)
- Vulnerability prompts (300 prompts)

**Toucan Talk: Hot Topics** ($2.99)
- Politics & Society (300 prompts)
- Technology & Future (300 prompts)
- Ethics & Morality (300 prompts)

**Toucan Trivia: Expert Mode** ($3.99)
- 10 specialized trivia decks
- More challenging questions
- Niche categories (e.g., "80s Music", "Space & Astronomy")

### 2. Individual Premium Decks

For users who want specific content without buying full collections.

**Pricing:** $0.99 - $1.99 per deck

**Guidelines:**
- 300-400 prompts per deck
- Highly specialized themes
- Can be purchased standalone or as part of collections

### 3. Seasonal/Limited Content

**Holiday Packs** ($1.99 - $2.99)
- Christmas Special
- Halloween Horror
- New Year's Eve
- Valentine's Day

Available as limited-time purchases or seasonal unlocks.

### 4. Bundle Deals

**Ultimate Party Pack** ($14.99)
- All premium collections (normally $20+ value)
- One-time purchase unlocks everything
- Best value for power users

## Content Volume Guidelines

| Tier | Prompts Per Deck | Collections | Total Prompts |
|------|------------------|-------------|---------------|
| Free | ~100 | 1-2 per mode | 600-1000 |
| Premium Deck | 300-400 | N/A | 300-400 |
| Premium Collection | 300-400 per deck | 3-5 decks | 900-2000 |
| Ultimate Bundle | 300-400 per deck | All collections | 5000+ |

## Promo Code Strategy

### Code Types

**1. Launch Codes** (Limited quantity)
- Early adopters get free premium content
- Example: `TOUCAN2025` unlocks one premium collection

**2. Influencer Codes** (Unlimited uses, tracked)
- Partner with content creators
- Example: `CREATOR50` gives 50% off first purchase
- Track redemptions per influencer

**3. Event Codes** (Time-limited)
- Trade shows, conventions, promotional events
- Example: `SXSW2025` unlocks special event deck

**4. Gift Codes** (Single-use)
- Generated for gifting
- Can be sent to friends
- Example: `GIFT-XXXX-YYYY-ZZZZ`

### Code Format
- All caps for easy typing
- Memorable but unique
- Format: `WORD####` or `WORD-WORD`

## Premium Deck Creation Checklist

Before creating a premium deck:

- [ ] Theme is distinct from free content
- [ ] 300-400 high-quality prompts
- [ ] Mix of difficulty levels
- [ ] Content tested with focus groups
- [ ] Appropriate content warnings (if needed)
- [ ] Deck description highlights value
- [ ] Splash art/visual design complete
- [ ] Priced appropriately for market

**Styling Requirements (Act Tou Premium Decks):**
- [ ] Unique CharadesTheme configured in `ToucanTheme.kt`
- [ ] High-contrast 3-color gradient chosen
- [ ] Text color readable against all gradient shades
- [ ] Theme tested in landscape with phone on forehead
- [ ] Visual style reflects premium/exclusive feel

**Styling Requirements (It Takes Tou Premium Collections):**
- [ ] Appropriate PromptType/animation selected for collection tone
- [ ] Consider custom animation if existing ones don't fit
- [ ] Background animation matches emotional depth of content
- [ ] Premium feel conveyed through animation quality

See `docs/content/content-expansion-guide.md` for detailed styling guidelines.

## Future Monetization Features

### Phase 1 (Current)
- ✅ Promo code redemption
- ✅ Collection unlocking
- ✅ Persistent purchase state

### Phase 2 (In-App Purchases)
- [ ] App Store / Play Store IAP integration
- [ ] Purchase restoration
- [ ] Receipt validation
- [ ] Subscription model exploration

### Phase 3 (Advanced)
- [ ] Deck marketplace
- [ ] User-generated content (with revenue share)
- [ ] Seasonal passes
- [ ] Cross-platform purchase sync

## Pricing Philosophy

**Free Tier:** Should be robust enough that users can enjoy the full experience
**Premium Tier:** Should feel like a significant upgrade in quality and quantity
**Pricing:** Competitive with similar party game apps ($0.99 - $4.99 range)
**Value:** Premium content should be 3-5x larger than free equivalents

## Marketing Copy Templates

### For Collection Descriptions:
```
"[Collection Name] - [Number] decks with [total prompts] professionally curated prompts. Never run out of fresh content!"
```

### For Individual Decks:
```
"[Deck Name] - [Number] hand-picked prompts. [Unique selling point]. Perfect for [target audience]."
```

### For Bundles:
```
"Get everything! [Number] decks, [total prompts] prompts. Best value - save [percentage]%!"
```

## Analytics to Track

- Promo code redemption rates
- Most popular collections
- Purchase timing (how long after install?)
- Deck usage frequency (which decks get played most?)
- User feedback on premium vs free content

## Next Steps

1. **Content Creation:** Expand existing decks to 200 prompts (see `content-expansion-guide.md`)
2. **Premium Development:** Create first 3-4 premium collections (300-400 prompts each)
3. **IAP Integration:** Implement App Store / Play Store purchases
4. **A/B Testing:** Test pricing tiers and bundle structures
5. **Marketing:** Launch with limited-time promo codes for early adopters
