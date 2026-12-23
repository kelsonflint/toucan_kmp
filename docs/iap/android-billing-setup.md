# Android billing setup (Google Play)

Toucan sells one non-consumable **premium unlock** on Android, product id `premium_unlock`
(`AndroidPurchaseManager` in `composeApp/src/androidMain/.../domain/purchase/`). The code is written
against Play Billing Library 9.x (`gradle/libs.versions.toml`, key `play-billing`).
Google requires Billing Library 8 or later for app updates (deadline Aug 31 2026; extensions ended
Nov 1 2026).

**Status:** code updated but not yet built or tested on a device. The Play Console steps below
have to be done by a person.

## What must be set up in Play Console

1. **Payments profile** linked to the developer account (Setup, then Payments profile).
2. **Upload a signed bundle with billing** to an Internal testing track. Products can't be tested
   until a build containing the billing library has been uploaded. See `docs/release/RELEASING.md`
   for signing.
3. **Create the product:** Monetize, then Products, then One-time products. Product id must be
   exactly `premium_unlock`. Set the price and **activate** it. (Play's menu names change; look for
   "One-time products" or "In-app products".)
4. **License testers:** Setup, then License testing. Add the Google accounts of your testers so
   they can buy without being charged.
5. **Install from the testing track** (opt-in link), not from Android Studio. Billing returns
   errors for sideloaded or debug-signed installs.

## Code behaviour to know

- Premium is granted when Play reports `premium_unlock` as purchased. The purchase is acknowledged
  immediately and again on each startup/restore if needed (unacknowledged purchases are refunded
  after 3 days).
- `App.kt` syncs from Play at startup (Android only), so reinstalling restores premium.
- Settings shows the purchase banner and Restore button on Android as well as iOS.
- **Grandfathering:** before this change, Android auto-granted premium and saved `has_premium =
  true`. Those installs keep premium. Changing that would need a reset migration, which would take
  paid content away from existing users.
- Pending purchases (for example cash payments or parental approval) report "pending approval" and
  are picked up on the next startup once they complete.
- If the product isn't found (not active, wrong id, or a non-Play install), the buy button stays
  disabled and the state is Unavailable.

## Test checklist

- [ ] Fresh install from the internal track: Premium locked, price shows from Play (not the $4.99 fallback).
- [ ] Buy as a license tester: confetti, decks unlock, no crash.
- [ ] Kill and relaunch: still premium.
- [ ] Uninstall, reinstall, no tap: premium restored automatically.
- [ ] Settings, Restore purchases: finds the purchase.
- [ ] Cancel the purchase sheet: app returns to normal, can retry.
- [ ] Airplane mode: friendly error, no hang.
- [ ] Release (R8) build: all of the above again, since R8 can break reflection-based code.
- [ ] Check in Play Console that the purchase shows as acknowledged.
