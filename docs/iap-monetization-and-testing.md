# In-App Purchase Monetization & Testing Guide

*Last Updated: 2025-03*

---

## 💰 Monetization Funnel - How Players Will Pay

### Current User Journey:

**1. Discovery → Value (Free Content)**
- User downloads app
- Gets **6 free decks** immediately:
  - It Takes Tou: "Getting Started" + "Friends & Groups" (6 decks)
  - Toucan Charades: "Essentials" (3 decks)
  - Funny Birds (3 decks)
  - Toucan Talk (3 decks)

**2. Engagement → Desire for More**
- Users play through free content
- Experience quality, have fun
- Want to explore deeper topics or new categories
- See **locked collections** in deck selection with 🔒 icon

**3. Conversion Triggers:**

   **Trigger A: Locked Collection Click** (Primary)
   - User browses decks → sees "Couples" or "Pop Culture" locked
   - Taps collection → Dialog opens with **Purchase tab (default)**
   - Shows benefits: "All 14+ decks • All future content • $4.99"
   - **One tap to purchase** - friction-free

   **Trigger B: Premium Banner** (Awareness)
   - Visible on HomeScreen every time
   - "Unlock Premium - 14+ exclusive decks • All future content"
   - Navigates to Settings when tapped

   **Trigger C: Settings** (Direct Intent)
   - Users exploring settings see Premium status
   - "Restore Purchases" for previous buyers

### Why This Works:

✅ **Freemium Done Right**
- Enough free content to understand value (6 decks)
- Not so much they never need premium (14 locked decks)
- Clear premium benefits

✅ **Low Friction**
- Purchase dialog appears exactly when desire is highest (locked collection tap)
- Single payment, no subscription
- Clear value prop: "All future content"

✅ **Social Proof**
- Users play with friends → discuss premium content
- "Let's get the Spicy deck" → group purchase motivation

---

## 📱 Testing IAP on iOS Physical Devices

### Prerequisites:

**1. Apple Developer Account**
- Need paid developer membership ($99/year)
- Access to App Store Connect

**2. App Store Connect Setup**

### Step-by-Step iOS Testing Guide:

#### **Phase 1: Configure Product in App Store Connect**

1. **Go to App Store Connect** → Your App → Features → In-App Purchases

2. **Create New In-App Purchase:**
   - Click **"+"** button
   - Select **"Non-Consumable"**
   - Product ID: `com.kelson.toucan.premium_unlock`
   - Reference Name: `Premium Unlock`
   - Price: **$4.99 USD** (Tier 5)

3. **Add Localizations:**
   - **Display Name**: Premium Unlock
   - **Description**: Unlock all premium content including 14+ exclusive decks and all future premium releases. One-time payment with lifetime access.

4. **Review Information:**
   - Upload a screenshot showing the purchase dialog
   - Add review notes if needed

5. **Save** (Product will be "Ready to Submit" - that's fine for sandbox testing)

#### **Phase 2: Create Sandbox Test Account**

1. **App Store Connect** → Users and Access → Sandbox → Testers

2. **Click "+" to add tester:**
   - Email: Use a **NEW email** (can't be your main Apple ID)
   - Password: Make it memorable
   - First/Last Name
   - Region: United States (or your region)

3. **Save** - You'll receive a verification email

**⚠️ Important:**
- DON'T use your real Apple ID
- Create a fresh email like `toucan.test@gmail.com`
- This account will NEVER be charged real money

#### **Phase 3: Build & Install on Physical Device**

1. **Xcode Setup:**
   ```bash
   cd /Users/kelson/Documents/workplace/toucan_kmp
   open iosApp/iosApp.xcodeproj
   ```

2. **Signing & Capabilities:**
   - Select iosApp target
   - Signing & Capabilities tab
   - Team: Select your developer account
   - Bundle Identifier: Ensure it matches App Store Connect

3. **Build Configuration:**
   - Select your physical iPhone in device dropdown
   - Build configuration: **Debug** (not Release)
   - Product → Archive is NOT needed for sandbox testing

4. **Run on Device:**
   - Click **Play button** in Xcode
   - App installs and launches on your iPhone

#### **Phase 4: Test Purchase Flow**

1. **Sign Out of Real App Store:**
   - iPhone Settings → Your Name → Media & Purchases → Sign Out
   - **OR** just don't be signed in

2. **Launch Toucan App:**
   - You'll see premium banner on HomeScreen

3. **Initiate Purchase:**
   - Tap premium banner OR tap locked collection
   - Choose "Purchase" tab
   - Tap "Purchase Premium" button

4. **Sandbox Prompt Appears:**
   - iOS shows: "Sign in to the App Store"
   - **Use your sandbox test account** email/password
   - iOS adds `[Environment: Sandbox]` label

5. **Confirm Purchase:**
   - Shows $4.99 price
   - Tap "Buy"
   - **No actual charge happens**

6. **Verify Unlock:**
   - All premium decks should unlock immediately
   - Premium banner disappears
   - Settings shows "Premium Status: Active"

#### **Phase 5: Test Restore Purchases**

1. **Delete app from device**

2. **Reinstall via Xcode** (Run again)

3. **Go to Settings → Purchases**

4. **Tap "Restore Purchases"**

5. **Sandbox login appears again** (use same test account)

6. **Verify:** Premium should be restored

---

## 🧪 Testing Checklist:

### **Happy Path:**
- [ ] Fresh install → see premium banner
- [ ] Tap locked collection → purchase dialog appears
- [ ] Purchase tab is default (not promo code)
- [ ] Price shows correctly (localized)
- [ ] Purchase succeeds
- [ ] Premium unlocks immediately
- [ ] Banner disappears
- [ ] Settings shows "Active"

### **Edge Cases:**
- [ ] Cancel purchase → nothing unlocks
- [ ] Airplane mode → appropriate error
- [ ] Restore with no purchase → "No purchases found"
- [ ] Restore with purchase → premium restored
- [ ] Purchase while already premium → "Already purchased" message

### **Dev Mode Testing:**
- [ ] Enable dev mode (tap logo 7 times)
- [ ] Force unlock premium → all decks unlock
- [ ] Force lock premium → banner reappears
- [ ] Reset all unlocks → everything locks

---

## 🐛 Common iOS Sandbox Issues & Fixes:

**Issue: "Cannot connect to iTunes Store"**
- Solution: Make sure you're using Debug build, not Release
- Solution: Check internet connection
- Solution: Sign out of real Apple ID completely

**Issue: Price shows as $0.00**
- Solution: Product not yet approved in App Store Connect (that's OK for sandbox)
- Solution: Wait a few minutes after creating product
- Solution: Restart app

**Issue: "This In-App Purchase has already been bought"**
- Solution: Sandbox accounts remember purchases
- Solution: Use a different sandbox test account
- Solution: OR go to Settings → App Store → Sandbox Account → Manage → Clear purchase history

**Issue: Purchase completes but nothing unlocks**
- Solution: Check console logs in Xcode for errors
- Solution: Verify `unlockPremium()` is being called
- Solution: Check `hasPremium` StateFlow updates

---

## 🤖 Testing IAP on Android Physical Devices

### Prerequisites:

**1. Google Play Console Account**
- Need Google Play Developer account ($25 one-time fee)
- Access to Google Play Console

**2. Google Play Console Setup**

### Step-by-Step Android Testing Guide:

#### **Phase 1: Configure Product in Google Play Console**

1. **Go to Google Play Console** → Your App → Monetize → In-app products

2. **Create New Product:**
   - Click **"Create product"**
   - Product ID: `premium_unlock`
   - Name: `Premium Unlock`
   - Description: Unlock all premium content including 14+ exclusive decks and all future premium releases. One-time payment with lifetime access.
   - Price: **$4.99 USD**
   - Status: **Active**

3. **Save and Activate**

#### **Phase 2: Set Up License Testing**

1. **Google Play Console** → Settings → License Testing

2. **Add Test Accounts:**
   - Enter Gmail addresses that can test purchases
   - These accounts can make test purchases without being charged

3. **License Test Response:** Select **RESPOND_NORMALLY**

#### **Phase 3: Build & Install on Physical Device**

1. **Android Studio Setup:**
   - Open Android Studio
   - Build → Select Build Variant → Debug

2. **Enable Developer Options on Device:**
   - Settings → About Phone → Tap "Build Number" 7 times
   - Settings → System → Developer Options → Enable

3. **Install APK:**
   - Connect device via USB
   - Run app from Android Studio
   - OR build APK: Build → Build Bundle(s) / APK(s) → Build APK(s)

#### **Phase 4: Test Purchase Flow**

1. **Sign in with Test Account:**
   - Make sure device is signed into a Gmail account added to license testers

2. **Launch Toucan App:**
   - See premium banner on HomeScreen

3. **Initiate Purchase:**
   - Tap premium banner OR tap locked collection
   - Choose "Purchase" tab
   - Tap "Purchase Premium" button

4. **Google Play Billing Appears:**
   - Shows purchase dialog
   - For test accounts: Shows "Test card, no charge"

5. **Confirm Purchase:**
   - Tap "Buy"
   - **No actual charge for test accounts**

6. **Verify Unlock:**
   - All premium decks unlock
   - Premium banner disappears

---

## 📊 Improving Conversion Rate (Future Ideas):

If conversion is low, consider:

1. **Limited-Time Offers:**
   - "Launch special: $3.99 for first week"
   - Create urgency

2. **Preview Content:**
   - Show 1-2 prompts from locked decks as "preview"
   - "Tap to unlock 48 more like this"

3. **Social Proof:**
   - "Join 10,000+ premium users"
   - Show number of premium decks

4. **Deck Bundles:**
   - Option to buy single collection for $1.99
   - OR all premium for $4.99 (better value)

5. **Gifting:**
   - "Buy premium for a friend"
   - Promo codes you can distribute

---

## 🎯 Quick Start Testing (Today):

### iOS:
```bash
# 1. Create sandbox account in App Store Connect
# 2. Configure product (5 minutes)
# 3. Open Xcode
cd /Users/kelson/Documents/workplace/toucan_kmp
open iosApp/iosApp.xcodeproj

# 4. Select your iPhone in device dropdown
# 5. Click Run (▶️ button)
# 6. App launches on your phone
# 7. Tap premium banner → Purchase → Use sandbox account
# 8. Verify unlock!
```

### Android:
```bash
# 1. Add test Gmail to license testers
# 2. Configure product in Play Console
# 3. Open Android Studio
# 4. Select device and click Run
# 5. Sign in with test account on device
# 6. Tap premium banner → Purchase
# 7. Verify unlock!
```

You can start testing **today** without submitting to App Review. Sandbox/license testing works immediately once the product is configured! 🚀

---

## 📈 Metrics to Track:

### Conversion Funnel:
1. **App Opens** → Total sessions
2. **Free Deck Plays** → Engagement with free content
3. **Locked Collection Taps** → Interest in premium
4. **Purchase Dialog Views** → Intent to purchase
5. **Completed Purchases** → Conversion rate
6. **Restore Purchases** → Retention/multi-device

### Key Performance Indicators:
- **Conversion Rate**: Purchases / Locked Collection Taps
- **ARPU** (Average Revenue Per User): Total Revenue / Total Users
- **Premium User %**: Premium Users / Total Users
- **Time to Purchase**: Days from install to first purchase

### Target Benchmarks (Industry Standards):
- Freemium conversion rate: **2-5%** is good
- Premium conversion rate: **10-15%** is excellent
- First-week conversion: **30-40%** of total conversions

---

## 🔒 Premium Content Inventory:

### Free Content (6 collections):
- **It Takes Tou**: Getting Started, Friends & Groups
- **Toucan Charades**: Essentials
- **Funny Birds**: All decks
- **Toucan Talk**: All decks

### Premium Content (4 collections):
- **It Takes Tou**: Couples, Growth & Reflection
- **Toucan Charades**: Pop Culture, Themed Nights

### Total: 14+ premium decks unlocked with purchase

---

## 🚀 Launch Readiness:

### Before Production Release:

**iOS:**
- [ ] Create product in App Store Connect
- [ ] Test with sandbox account on physical device
- [ ] Verify purchase flow works
- [ ] Verify restore works
- [ ] Submit IAP for review (along with app)
- [ ] Get approval before release

**Android:**
- [ ] Create product in Play Console
- [ ] Test with license tester account
- [ ] Verify purchase flow works
- [ ] Verify restore works
- [ ] Activate product
- [ ] Product goes live with app release

**Both Platforms:**
- [ ] Test migration for existing promo code users
- [ ] Verify dev mode testing controls work
- [ ] Test all error scenarios
- [ ] Prepare support documentation for IAP issues

---

## 📞 Support Scenarios:

### Common User Issues:

**"I purchased but it's still locked"**
1. Have them tap "Restore Purchases" in Settings
2. If that fails, verify they're using the same Apple ID/Google account
3. Check App Store Connect / Play Console for transaction

**"I want a refund"**
- Direct to Apple/Google refund process
- Apple: reportaproblem.apple.com
- Google: Play Store → Account → Purchase history

**"It charged me twice"**
- Check transaction history in App Store Connect / Play Console
- Usually only one charge, but may show pending + completed
- Direct to platform support if actual duplicate charge

**"I switched phones, how do I get premium?"**
- Settings → Purchases → Restore Purchases
- Must use same Apple ID / Google account

---

## 🎨 UI/UX Best Practices:

### Purchase Dialog:
- ✅ Show benefits clearly (list format with checkmarks)
- ✅ Display localized price prominently
- ✅ Single-tap purchase flow
- ✅ Clear error messages
- ✅ Loading states during purchase

### Premium Banner:
- ✅ Visible but not obtrusive
- ✅ Matches app design language
- ✅ Disappears after purchase
- ✅ Clear call-to-action

### Locked Content:
- ✅ Show what's locked (transparency)
- ✅ Lock icon + reduced opacity
- ✅ Tappable with immediate value prop
- ✅ Preview content when possible

---

## 🔧 Technical Implementation Summary:

### Architecture:
- **PurchaseManager**: KMP interface with platform implementations
- **UnlockRepository**: Manages `hasPremium` flag with persistent storage
- **Migration**: Auto-grants premium to users who unlocked all collections via promo codes

### Product IDs:
- **iOS**: `com.kelson.toucan.premium_unlock`
- **Android**: `premium_unlock`

### Price:
- **$4.99 USD** globally (auto-converts to local currency)

### Type:
- **Non-Consumable** (iOS) / **One-time** (Android)
- Permanent unlock, syncs via Apple ID / Google account

---

## 📝 Release Notes Template:

```
Version X.X - Premium Content Available!

Unlock 14+ exclusive premium decks for just $4.99!

New Features:
• Premium unlock now available - one payment, lifetime access
• All future premium content included
• Restore purchases on new devices

Premium Includes:
• It Takes Tou: Couples & Growth collections
• Toucan Charades: Pop Culture & Themed collections
• All future premium deck releases

Bug Fixes:
• [List any other fixes]
```
