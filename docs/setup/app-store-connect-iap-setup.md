# App Store Connect - In-App Purchase Setup Guide

*Complete field-by-field guide for configuring Premium Unlock*

---

## 📋 General Information

### **Reference Name**
```
Premium Unlock
```
- Internal tracking name (not visible to customers)
- Used in App Store Connect and Sales reports
- Can be edited anytime without review

### **Product ID** ⚠️ CRITICAL - Cannot be changed after saving
```
com.kelson.toucan.premium_unlock
```
- **IMPORTANT:** Must match exactly what's in the code (`IOSPurchaseManager.kt` line 18)
- Cannot be reused if deleted
- Cannot be edited after saving

### **Type**
```
Non-Consumable
```
- One-time purchase
- Permanent unlock
- Restores across devices

### **Review Notes**
```
This In-App Purchase unlocks all premium content in the Toucan party game app.

Premium content includes:
- 6 additional premium decks (14+ total premium decks)
- All future premium deck releases
- No subscription, one-time payment for lifetime access

Testing:
- Premium banner appears on HomeScreen for non-premium users
- Tapping locked collections shows purchase dialog
- After purchase, all locked decks unlock immediately
- Settings screen shows "Premium Status: Active"

To test:
1. Launch app (fresh install preferred)
2. Tap premium banner on HomeScreen OR
3. Navigate to any game mode, tap a locked collection
4. Purchase dialog appears with "Purchase" tab selected
5. Complete sandbox purchase
6. Verify all premium collections unlock
7. Verify banner disappears from HomeScreen
8. Verify Settings shows "Premium Status: Active"

Restore Purchases:
- Available in Settings → Purchases → "Restore Purchases" button
- Restores premium status when user reinstalls or changes devices
```
- Helpful context for App Review team
- Max 4000 characters (we're well under)

---

## 🖼️ Images

### **Promotional Image** (Required for App Store visibility)

**Requirements:**
- Format: JPG or PNG
- Dimensions: **1024 x 1024 pixels**
- Resolution: 72 dpi
- Color Space: RGB
- Flattened, no rounded corners

**Recommended Design:**
```
┌─────────────────────────┐
│   ⭐ PREMIUM ⭐         │
│                         │
│   Unlock All Content    │
│                         │
│   • 14+ Exclusive Decks │
│   • All Future Content  │
│   • Lifetime Access     │
│                         │
│       $4.99             │
└─────────────────────────┘
```

**Design Notes:**
- Use Toucan brand colors (green background, white text)
- Include premium benefits
- Keep it simple and readable at small sizes
- Can create in Figma, Canva, or Photoshop

### **App Review Screenshot** (Required)

**What to capture:**
- Screenshot of the purchase dialog showing:
  - "Unlock Premium" header
  - List of premium benefits with checkmarks
  - Price display
  - "Purchase Premium" button
  - Collection details at bottom

**How to capture:**
1. Run app on simulator or device
2. Tap a locked collection
3. Take screenshot of dialog
4. Upload to App Store Connect

**Specifications:**
- Use any supported iOS device screenshot size
- iPhone 15 Pro Max (1290 x 2796) recommended
- Must clearly show the In-App Purchase offer

---

## 🌍 Localizable Information

**At minimum, add English (U.S.)** - Can add more languages later

### **Display Name** (Max 30 characters, shows on App Store)
```
Premium Unlock
```
- Exactly 14 characters ✓
- Clear and descriptive
- Matches product purpose

**Alternative options if needed:**
```
Unlock All Content    (18 chars)
Premium Access        (14 chars)
All Premium Decks     (17 chars)
```

### **Description** (Max 45 characters, shows on App Store if promoted)
```
14+ decks, all future content, $4.99
```
- Exactly 36 characters ✓
- Highlights key value props
- Includes price for transparency

**Alternative options:**
```
Unlock all premium decks for life          (36 chars)
All exclusive content + future updates     (42 chars)
14+ premium decks & all future releases    (43 chars)
```

---

## 💰 Pricing

### **Price**
```
Tier 5 → $4.99 USD
```

**Global Pricing (Auto-converts):**
- United States: $4.99
- Canada: $6.99 CAD
- United Kingdom: £4.99
- European Union: €5.49
- Australia: $7.99 AUD
- Japan: ¥800
- *(Apple handles currency conversion)*

### **Availability**
```
✓ All territories
```
- Make available worldwide
- Same price tier applies globally

---

## 🎯 Promotional Settings (Optional)

### **Show to all App Store users**
```
☐ Unselected (Don't check this)
```
- Leave unchecked for now
- Users must have app installed to see IAP promoted
- Can enable later for broader discovery

**Why unchecked:**
- App Store promotion works better after you have reviews/ratings
- Focus on in-app conversion first
- Can enable in future update

---

## ✅ Complete Setup Checklist

### **Before Saving:**
- [ ] Reference Name: `Premium Unlock`
- [ ] Product ID: `com.kelson.toucan.premium_unlock` ⚠️ Triple-check this!
- [ ] Type: Non-Consumable
- [ ] Review Notes: Copied from above
- [ ] Price: Tier 5 ($4.99)
- [ ] Availability: All territories

### **After Saving (Can edit later):**
- [ ] Promotional Image uploaded (1024x1024)
- [ ] App Review Screenshot uploaded
- [ ] Display Name: `Premium Unlock`
- [ ] Description: `14+ decks, all future content, $4.99`

### **Status Progression:**
1. **Missing Metadata** → Upload images and add localization
2. **Ready to Submit** → Wait for app submission
3. **Waiting for Review** → Submitted with app
4. **In Review** → Apple is reviewing
5. **Approved** → Ready for sale! ✅

---

## 🧪 Testing Before Submission

### **Sandbox Testing (Available immediately):**

1. **Create Sandbox Tester:**
   - App Store Connect → Users and Access → Sandbox Testers
   - Add new tester with fresh email
   - Don't use real Apple ID

2. **Test on Physical Device:**
   ```bash
   # Build and run from Xcode
   open iosApp/iosApp.xcodeproj
   # Select device → Run
   ```

3. **Verify Product Loads:**
   - Check Xcode console for product query success
   - Price should display in purchase dialog
   - If shows $0.00, wait a few minutes and restart app

4. **Test Purchase:**
   - Tap premium banner
   - See `[Environment: Sandbox]` label
   - Use sandbox tester credentials
   - Verify unlock happens

5. **Test Restore:**
   - Delete app
   - Reinstall
   - Settings → Restore Purchases
   - Verify premium restored

---

## 🚨 Common Setup Mistakes

### ❌ **Wrong Product ID**
```
premium_unlock ← WRONG (Android format)
com.kelson.toucan.premium_unlock ← CORRECT (iOS)
```
- Must include full bundle ID prefix
- Must match code exactly

### ❌ **Wrong Type**
```
Consumable ← Can be purchased repeatedly (wrong)
Auto-Renewable Subscription ← Recurring payment (wrong)
Non-Consumable ← One-time permanent unlock ✓ CORRECT
```

### ❌ **Missing Localizations**
- Must add at least one language (English U.S.)
- Display Name and Description required
- Can't submit without this

### ❌ **No Review Screenshot**
- Required field
- Must clearly show the IAP offer
- Can't submit without this

---

## 📝 Submission Workflow

### **Step 1: Create IAP (Now)**
- Fill in all fields above
- Save
- Status: "Ready to Submit"

### **Step 2: Submit with App**
- When you submit app for review
- Select IAP in "In-App Purchases" section
- Both review together

### **Step 3: Review Process**
- Apple reviews IAP functionality
- Typically takes 1-3 days (with app review)
- May ask questions in Resolution Center

### **Step 4: Approval**
- IAP approved when app approved
- Goes live when app goes live
- Start earning! 💰

---

## 🎨 Creating Promotional Image (Quick Guide)

### **Option 1: Figma/Canva**
1. Create 1024x1024px canvas
2. Background: Toucan green (#9ad494) or dark (#2D2D2D)
3. Add text:
   ```
   ⭐ PREMIUM ⭐

   Unlock All Content

   • 14+ Exclusive Decks
   • All Future Content
   • Lifetime Access

   $4.99
   ```
4. Export as PNG, 72dpi

### **Option 2: Screenshot + Edit**
1. Take screenshot of purchase dialog
2. Crop to square (1024x1024)
3. Add subtle border/background
4. Export

### **Option 3: Professional Design**
- Hire on Fiverr: $10-20
- Provide brand colors and text
- Get high-quality result

---

## 📊 Post-Launch Analytics

### **View in App Store Connect:**
- App Store Connect → Sales and Trends
- Filter by: In-App Purchase
- Metrics available:
  - Units sold
  - Revenue
  - Refunds
  - Conversion rate (if promoted)

### **Key Metrics to Watch:**
- **Daily purchases**: Track adoption rate
- **Refund rate**: Should be <2%
- **Revenue per day**: Track growth
- **Sandbox vs Production**: Compare test vs real purchases

---

## 🔄 Updating IAP Later

### **Can Edit Without Review:**
- ✅ Reference Name
- ✅ Review Notes
- ✅ Availability (territories)
- ✅ Promotional settings

### **Requires Review:**
- ⚠️ Display Name
- ⚠️ Description
- ⚠️ Promotional Image
- ⚠️ Review Screenshot
- ⚠️ Price (can change tier anytime, but takes effect after review)

### **Cannot Edit Ever:**
- 🚫 Product ID (permanent!)
- 🚫 Type (Non-Consumable)

---

## 💡 Pro Tips

1. **Test Early, Test Often:**
   - Set up sandbox testing before app submission
   - Verify product loads correctly
   - Test all edge cases

2. **Clear Review Notes:**
   - Explain exactly what premium unlocks
   - Provide testing instructions
   - Speeds up review process

3. **Price Strategy:**
   - $4.99 is the sweet spot for premium unlocks
   - Consider $2.99 launch special (change tier later)
   - Monitor competitor pricing

4. **Promotional Image:**
   - Keep it simple and readable
   - Match your app's design language
   - Test at different sizes (looks good as thumbnail?)

5. **Localization:**
   - Start with English
   - Add languages as user base grows
   - Focus on top markets (US, UK, Canada, Australia)

---

## 📞 If You Get Stuck

### **App Store Connect Help:**
- Click "?" in top-right corner
- Live chat available
- Response usually within 24 hours

### **Common Questions:**

**Q: Can I test before submitting app?**
A: Yes! Sandbox testing works immediately after creating IAP.

**Q: Do I need to submit IAP separately?**
A: No, submit it WITH your app in the same submission.

**Q: What if IAP is rejected but app is approved?**
A: Rare, but you can fix IAP and resubmit without resubmitting app.

**Q: Can I change the price later?**
A: Yes, change tier anytime. Takes effect after review (usually quick).

---

## ✅ Final Pre-Submission Checklist

Before clicking "Submit for Review":

- [ ] Product ID exactly matches code: `com.kelson.toucan.premium_unlock`
- [ ] Type is "Non-Consumable"
- [ ] Price is Tier 5 ($4.99)
- [ ] All territories selected
- [ ] Promotional image uploaded (1024x1024, 72dpi)
- [ ] Review screenshot uploaded
- [ ] English (U.S.) localization added
- [ ] Display Name: 30 chars or less
- [ ] Description: 45 chars or less
- [ ] Review notes include testing instructions
- [ ] Tested successfully in sandbox
- [ ] Verified with physical device, not just simulator

**You're ready to submit! 🚀**
