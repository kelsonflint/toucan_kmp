# IAP Implementation Checklist

*Complete task list from implementation to launch*

---

## ✅ **COMPLETED** - Implementation Phase

- [x] Create PurchaseManager interface (KMP common)
- [x] Implement AndroidPurchaseManager with Google Play Billing
- [x] Implement IOSPurchaseManager with StoreKit
- [x] Add Android Billing dependency to build.gradle.kts
- [x] Update UnlockRepository with `hasPremium` flag
- [x] Add migration logic for existing promo code users
- [x] Add `unlockPremium()` and `lockPremium()` methods
- [x] Add premium banner to HomeScreen
- [x] Update LockedCollectionDialog with Purchase + Promo Code tabs
- [x] Update Settings screen with premium status
- [x] Add "Restore Purchases" button to Settings
- [x] Add dev mode controls for testing premium
- [x] Update App navigation for onUnlockPremium
- [x] Hide ToucanDrink and ToucanTrivia from menus
- [x] Remove ToucanDrink promo codes from UnlockRepository
- [x] Create IAP monetization documentation
- [x] Create App Store Connect setup guide
- [x] Android debug build successful

---

## 🔧 **TODO** - Testing Phase (Before Submission)

### **Phase 1: Local Testing (Dev Mode)**

- [ ] **Test Dev Mode Controls:**
  - [ ] Enable dev mode (tap logo 7 times)
  - [ ] Force unlock premium → verify all decks unlock
  - [ ] Force lock premium → verify banner reappears
  - [ ] Reset all unlocks → verify everything locks
  - [ ] Unlock all collections → verify master unlock works

### **Phase 2: iOS Sandbox Testing (Physical Device)**

#### **Setup:**
- [ ] Create Apple Developer account (if needed)
- [ ] Create app in App Store Connect
- [ ] Configure IAP product in App Store Connect:
  - [ ] Product ID: `com.kelson.toucan.premium_unlock`
  - [ ] Type: Non-Consumable
  - [ ] Price: Tier 5 ($4.99)
  - [ ] Reference Name: Premium Unlock
  - [ ] Add localizations (Display Name + Description)
  - [ ] Upload promotional image (1024x1024)
  - [ ] Upload review screenshot
  - [ ] Add review notes
- [ ] Create sandbox test account
- [ ] Build app in Xcode
- [ ] Install on physical iPhone

#### **Test Cases:**
- [ ] **Fresh Install → Purchase:**
  - [ ] Launch app → premium banner visible
  - [ ] Tap banner → navigate to Settings
  - [ ] OR tap locked collection → dialog appears
  - [ ] Purchase tab is default (not promo code)
  - [ ] Price displays correctly (not $0.00)
  - [ ] Tap "Purchase Premium"
  - [ ] Sandbox login appears with `[Environment: Sandbox]`
  - [ ] Complete purchase
  - [ ] All premium decks unlock immediately
  - [ ] Banner disappears from HomeScreen
  - [ ] Settings shows "Premium Status: Active"

- [ ] **Restore Purchases:**
  - [ ] Delete app from device
  - [ ] Reinstall via Xcode
  - [ ] Premium should be locked
  - [ ] Settings → Restore Purchases
  - [ ] Premium status restored
  - [ ] All decks unlocked

- [ ] **Edge Cases:**
  - [ ] Cancel purchase → nothing changes
  - [ ] Already purchased → appropriate message
  - [ ] Airplane mode → error handling
  - [ ] Promo code still works alongside IAP

### **Phase 3: Android Testing (Physical Device)**

#### **Setup:**
- [ ] Create Google Play Console account (if needed)
- [ ] Create app in Play Console
- [ ] Configure IAP product:
  - [ ] Product ID: `premium_unlock`
  - [ ] Price: $4.99
  - [ ] Status: Active
- [ ] Add license testing email
- [ ] Build and install APK
- [ ] Sign in with test account on device

#### **Test Cases:**
- [ ] Fresh install → purchase flow
- [ ] Restore purchases
- [ ] Cancel purchase
- [ ] Edge cases

### **Phase 4: Migration Testing**

- [ ] User with KELSON code → auto-upgrade to premium
- [ ] User with all premium collections unlocked → auto-upgrade
- [ ] User with partial unlocks → keeps unlocks, no auto-premium
- [ ] Fresh user → must purchase

---

## 📱 **TODO** - App Store Preparation

### **iOS App Store Connect:**

#### **App Information:**
- [ ] Bundle ID matches Xcode project
- [ ] App Name: "Toucan"
- [ ] Subtitle (30 chars): "Party Games & Connections"
- [ ] Primary Category: Games > Card
- [ ] Secondary Category: Games > Casual

#### **App Privacy:**
- [ ] Privacy Policy URL (if required)
- [ ] Data collection: None (no account, no tracking)
- [ ] In-App Purchases: Declared

#### **App Store Screenshots:**
- [ ] iPhone 6.7" (iPhone 15 Pro Max): 3-10 screenshots
- [ ] iPhone 6.5" (iPhone 14 Plus): Required
- [ ] Screenshot ideas:
  - HomeScreen with game modes
  - Game in action (charades, It Takes Tou)
  - Deck selection showing variety
  - Premium unlock dialog (shows value)
  - Multiplayer gameplay

#### **App Store Description:**
```
Bring People Closer Through Play

Toucan transforms ordinary hangouts into unforgettable moments of connection. Whether you're looking to deepen bonds with your partner, laugh until you cry with friends, or break the ice with new people, Toucan has the perfect game mode for every vibe.

6+ WAYS TO CONNECT:

🎭 Act Tou (Charades) - Hold the phone on your forehead and guess what your friends are acting out. Tilt to score, laugh together, and watch the magic happen.

💬 Toucan Talk - Skip small talk. Choose from thought-provoking discussion prompts that spark real conversations and bring your group closer.

💑 It Takes Tou - Intimate questions designed for couples and close friends. Each player sees prompts on their own device for deeper, more personal connections.

🕵️ Funny Birds & Toucan Mafia - Multiplayer games where strategy meets laughter. Connect with friends on their own devices for next-level fun.

PLAY YOUR WAY:
• Pass & Play: One phone, endless laughs
• Multiplayer Mode: Everyone joins on their own device

DECKS FOR EVERY MOMENT:
• Wholesome fun for family game nights
• Deep questions for meaningful date nights
• Wild prompts for unforgettable parties
• Icebreakers for new friendships
• Spicy content for couples only

PREMIUM UNLOCK ($4.99):
• 14+ exclusive premium decks
• All future premium content
• One-time payment, lifetime access

Download Toucan and turn any gathering into something special.
```

#### **Promotional Text (170 chars max):**
```
Bring people closer through play. 6+ game modes from charades to intimate questions. Pass the phone or connect multiplayer. Make real connections, not just memories.
```

#### **Keywords (100 chars max):**
```
party,games,charades,couples,friends,multiplayer,questions,fun,group,social
```

#### **App Preview Video (Optional but Recommended):**
- [ ] 15-30 second video showing gameplay
- [ ] Shows multiple game modes
- [ ] Highlights both solo and multiplayer

#### **Build Upload:**
- [ ] Archive app in Xcode
- [ ] Upload to App Store Connect
- [ ] Select build for submission
- [ ] Include IAP in submission

### **Google Play Console:**

#### **Store Listing:**
- [ ] App name: "Toucan"
- [ ] Short description (80 chars):
  ```
  Party games that bring people together. Charades, questions, multiplayer fun!
  ```
- [ ] Full description (4000 chars max) - Use iOS description as base
- [ ] Screenshots (minimum 2, recommended 8)
- [ ] Feature graphic (1024x500)
- [ ] App icon (512x512)

#### **Content Rating:**
- [ ] Complete questionnaire
- [ ] Likely: ESRB Everyone 10+ (some suggestive themes in premium)

#### **Pricing & Distribution:**
- [ ] Free with in-app purchases
- [ ] All countries
- [ ] Ads: No

#### **App Content:**
- [ ] Target age: Teen
- [ ] Contains ads: No
- [ ] In-app purchases: Yes
- [ ] Content guidelines compliance

#### **Release:**
- [ ] Build APK/AAB
- [ ] Upload to Production track
- [ ] Link IAP product
- [ ] Submit for review

---

## 🐛 **TODO** - Bug Fixes & Polish

### **Known Issues to Address:**

- [ ] Fix deprecation warnings:
  - `mediumTopAppBarColors()` → use `topAppBarColors()` instead
  - In DeckSelectionScreen.kt line 137
  - In GameModeSelectionScreen.kt line 89

### **Nice-to-Have Polish:**

- [ ] Add loading spinner when initializing PurchaseManager
- [ ] Add haptic feedback on successful purchase (iOS)
- [ ] Add animation when premium unlocks
- [ ] Add confetti or celebration when purchase completes
- [ ] Add "What's included" expandable section in purchase dialog
- [ ] Add testimonials/reviews in premium dialog (after launch)

---

## 📊 **TODO** - Analytics & Monitoring (Post-Launch)

### **Track Key Metrics:**
- [ ] Set up analytics (Firebase, Mixpanel, etc.)
- [ ] Track events:
  - `app_opened`
  - `game_mode_selected`
  - `deck_played`
  - `locked_collection_tapped` ← Key conversion trigger
  - `premium_dialog_viewed`
  - `purchase_initiated`
  - `purchase_completed`
  - `purchase_cancelled`
  - `restore_purchases_tapped`
  - `promo_code_redeemed`

### **Monitor:**
- [ ] App Store Connect → Sales & Trends
- [ ] Google Play Console → Financial Reports
- [ ] Crash reports (Crashlytics)
- [ ] User reviews & ratings
- [ ] Refund requests
- [ ] Support tickets

---

## 🚀 **TODO** - Launch Day

### **Day Before Launch:**
- [ ] Test purchase flow one more time
- [ ] Verify IAP is approved and ready
- [ ] Prepare social media announcements
- [ ] Set up customer support email
- [ ] Create FAQ document
- [ ] Prepare refund policy
- [ ] Set up monitoring dashboards

### **Launch Day:**
- [ ] App goes live on App Store
- [ ] App goes live on Google Play
- [ ] Announce on social media
- [ ] Share with friends/family
- [ ] Post in relevant communities (careful with self-promotion rules)
- [ ] Monitor crash reports
- [ ] Respond to early reviews

### **Week 1 Post-Launch:**
- [ ] Check conversion rate (target: 2-5%)
- [ ] Monitor reviews for IAP issues
- [ ] Fix critical bugs if any
- [ ] Gather user feedback
- [ ] Plan updates based on feedback

---

## 📝 **TODO** - Documentation Updates

- [x] IAP monetization guide
- [x] App Store Connect setup guide
- [ ] Update README.md with IAP info
- [ ] Create troubleshooting guide for common IAP issues
- [ ] Document support process for purchase problems
- [ ] Create internal testing guide for QA/beta testers

---

## 🎨 **TODO** - Assets Needed

### **For App Stores:**
- [ ] **App Icon** (1024x1024, no transparency)
- [ ] **Screenshots** (per platform requirements)
- [ ] **Feature Graphic** (Google Play: 1024x500)
- [ ] **Promotional Image for IAP** (1024x1024) - Shows in App Store
- [ ] **App Preview Video** (Optional but recommended)

### **For Purchase Dialog:**
- [ ] Currently using text/icons - looks good ✓
- [ ] Optional: Add custom premium badge graphic

---

## 💰 **Financial Setup**

### **iOS:**
- [ ] Set up banking info in App Store Connect
- [ ] Tax forms (W-9 or equivalent)
- [ ] Paid Applications Agreement signed
- [ ] Bank account verified

### **Android:**
- [ ] Set up merchant account in Google Play Console
- [ ] Banking information
- [ ] Tax information
- [ ] Payment profile verified

---

## 🔐 **Legal & Compliance**

- [ ] Privacy Policy (even if minimal data collection)
- [ ] Terms of Service
- [ ] Refund Policy (Apple/Google policies apply)
- [ ] Age-appropriate content ratings
- [ ] Comply with App Store Review Guidelines
- [ ] Comply with Google Play Developer Policies

---

## 📞 **Support Preparation**

### **Common Support Scenarios:**

**"I purchased but content is still locked"**
- [ ] Create support response template
- [ ] Guide: Settings → Restore Purchases

**"How do I get a refund?"**
- [ ] Document Apple refund process
- [ ] Document Google refund process

**"I switched phones"**
- [ ] Guide: Restore Purchases button
- [ ] Must use same Apple ID/Google account

**"What's included in premium?"**
- [ ] List all premium collections
- [ ] Clarify "all future content"

**Promo Code Issues:**
- [ ] Invalid code message
- [ ] Already unlocked message
- [ ] Code redemption guide

---

## 🎯 **Priority Order (What to do first)**

### **This Week:**
1. ✅ Code implementation (DONE)
2. 🔨 Fix deprecation warnings
3. 📱 Test dev mode controls
4. 📱 Set up App Store Connect IAP product
5. 📱 Create sandbox test account
6. 📱 Test purchase flow on physical iPhone

### **Next Week:**
7. 🎨 Create app screenshots
8. 📝 Write app descriptions
9. 🎨 Create promotional image for IAP
10. 📱 Submit to App Store for review

### **Week After:**
11. 🤖 Set up Google Play Console
12. 📱 Test Android purchase flow
13. 🚀 Launch on both platforms
14. 📊 Monitor metrics and respond to feedback

---

## ✅ **Current Status: Implementation Complete**

**You are here:** ✅ Code Complete → 🔨 Testing Phase

**Next immediate action:** Test on physical iPhone with sandbox account

**Estimated time to launch:** 1-2 weeks (depending on App Review speed)
