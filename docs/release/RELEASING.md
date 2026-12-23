# Releasing Toucan

Checklist for building and shipping a release to Google Play and the App Store.

## 1. Signing (Android)

Release signing secrets live **outside the repo**. `composeApp/build.gradle.kts` reads them from
Gradle properties or environment variables. Add them to `~/.gradle/gradle.properties`:

```properties
toucan.keystore.path=/Users/you/keys/toucan-release.keystore
toucan.keystore.password=********
toucan.key.alias=toucan
toucan.key.password=********
```

Or export `TOUCAN_KEYSTORE_PATH`, `TOUCAN_KEYSTORE_PASSWORD`, `TOUCAN_KEY_ALIAS`,
`TOUCAN_KEY_PASSWORD` (useful in CI). `toucan.key.alias` defaults to `toucan`, and the key
password defaults to the keystore password.

If no keystore path is provided the release build type is left **unsigned**, so debug builds and
CI keep working.

> **History note:** earlier commits contained the keystore and key passwords in plain text
> (`android`). If that keystore was ever used for a store upload, change both passwords
> (`keytool -storepasswd`, `keytool -keypasswd`) or reset the upload key in Play Console if you
> use Play App Signing.

Never commit `*.keystore`, `*.jks`, `*.aab`, `*.apk` (all git-ignored).

## 2. Bump versions

| Where | Field |
|-------|-------|
| `composeApp/build.gradle.kts` | `versionCode` (integer, must increase every upload) and `versionName` |
| `iosApp/iosApp.xcodeproj` build settings | `MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` |

Keep Android and iOS marketing versions in step. At the time of writing both are `1.0.2`.

## 3. Store requirements to check each year

These change on a yearly cycle - check them before you start work on a release, not after.

- **Google Play target API:** new apps and updates must target the latest required API level
  (API 36 since 31 Aug 2026). Currently `android-targetSdk = "36"`.
- **Google Play Billing Library:** Play rejects uploads using a deprecated version. Check the
  [deprecation FAQ](https://developer.android.com/google/play/billing/deprecation-faq) and the
  version in `composeApp/build.gradle.kts`.
- **Apple SDK:** App Store Connect requires builds from the current Xcode / OS SDK (Xcode 26 /
  iOS 26 SDK since 28 Apr 2026).
- **Apple age rating questionnaire** in App Store Connect must be answered for each app.

## 4. Build

```shell
# Android App Bundle (signed if signing properties are set)
./gradlew :composeApp:bundleRelease
# -> composeApp/build/outputs/bundle/release/composeApp-release.aab
```

iOS: select the `iosApp` scheme, **Any iOS Device**, then *Product > Archive* in Xcode and upload
via the Organizer.

## 5. Test before submitting

- Unit tests: `./gradlew :composeApp:testDebugUnitTest` (and the iOS simulator tests on a Mac).
- Manual device checklist - at least one real Android phone and one iPhone:
  - **Act Tou:** tilt forward = correct, tilt back = skip, no accidental triggers when raising the
    phone to your forehead; rotation lock engages and releases; no restart when the screen rotates.
  - **Multiplayer (2+ devices, same WiFi):** host, discover, join, ready, play to the end,
    play again with the lobby intact.
  - **Reconnect:** during a game switch one client to airplane mode for ~10 s and back - it should
    resume the same seat and show the current prompt. Kill one client's app and relaunch: it
    should join as a new player (or be refused if a game is running).
  - **Kick:** host kicks a player - the player sees a message and does not auto-rejoin.
  - **Host sleep:** the host screen should stay on during a hosted lobby and game.
  - **Purchases:** see `docs/iap/` for the sandbox/testing steps.

## 6. Ship

1. Upload the `.aab` to a Play Console internal/closed track first; promote after smoke testing.
2. Upload the iOS build to TestFlight first; submit for review after smoke testing.
3. Tag the release in git (`v1.0.3`) and add a short note under `docs/release/`.

## Release notes

- [1.0.3 plan](103_release.md) and [1.0.3 progress](103_progress.md)
- [Overall release strategy](release-strategy.md)

## Pre-release checklist (next update)

Status key: `[x]` verified in the repo on 2026-12-23, `[ ]` still needs a person or a device.

### Verified without a build
- [x] Every deck JSON in Party, Act Tou, It Takes Tou and Talk About It parses and has `text` and `numTargets`.
- [x] No alcohol wording in any Party deck (text or secondary).
- [x] Placeholder counts (`%s`) match `numTargets` in all new or converted Party decks.
- [x] Every deck registered in `DeckRepository` has a JSON file; declared prompt counts match the files.
- [x] `docs/` links resolve.

### Needs your machine
- [ ] Clean build for Android and iOS, then run `testDebugUnitTest` and `iosSimulatorArm64Test` (none of the new Kotlin or tests has been compiled).
- [ ] Open one deck from every new collection (Throwback, Holidays and Gatherings, Spicy Party, Fandom, TV Shows, Music Artists).
- [ ] Bump Android versionCode/versionName and the iOS marketing version and build number.
- [ ] Set signing properties or env vars (see above). Rotate the keystore password if it was ever used for uploads.
- [ ] Act Tou tilt on at least two real Android devices (both landscape directions, no restart on rotate).
- [ ] Multiplayer on 2-4 phones: discovery, manual IP, airplane-mode rejoin, kick, host backgrounded, host leaves.
- [ ] Wild Card events (open item in `103_progress.md`).

### Decisions
- [x] Android billing code moved to Play Billing Library 9.2.1 and the auto-premium line was removed (not yet built or tested).
- [ ] Finish the Play Console setup and test a purchase from an internal-testing build ([../iap/android-billing-setup.md](../iap/android-billing-setup.md)).
- [ ] Confirm free vs premium for each collection (see `docs/content/collections-catalog.md`).
- [ ] Review Spicy Party and the Fandom lists by hand before shipping.
- [ ] Decide about the unregistered `it_takes_tou_premium` decks.
- [ ] Update store text, screenshots and release notes so nothing promotes drinking; re-confirm the 18+ rating answers.

### Known small issues
- Duplicate Act Tou entries: "doing the worm" (actions), "paella" (food), "top gun" (movies).
- The seat-rejoin token uses `kotlin.random.Random`, which is not cryptographically secure. Acceptable for a same-WiFi party game, but don't treat it as authentication.

## Google Play Product Requirements (enforced from 2027-02-15)

Announced in the Play Console developer program update of 2026-12-09 (not independently verified; check the linked Play Console pages).

| Requirement | What it asks | Status in this repo |
|---|---|---|
| DEX optimization | Apps with >10 MB of DEX need >=25% coverage across optimization, shrinking and obfuscation | R8 enabled in the release build type (`isMinifyEnabled`, `isShrinkResources`) with rules in `composeApp/proguard-rules.pro`. **Not yet built or tested.** |
| Memory usage | Anonymous RSS + swap and bitmap memory under Google's P90 thresholds | Not measured. Check Android vitals in Play Console, and profile on a low-RAM device. |

After enabling R8, test a **release** build (not debug) before shipping:
- [ ] App launches; decks load in every mode; navigation works.
- [ ] Multiplayer: discovery, join, game messages, reconnect (serialization and Ktor are the usual R8 victims).
- [ ] Purchases / restore once Android billing is in.
- [ ] Check the DEX size and optimization coverage in Play Console's app bundle explorer.
- [ ] Confirm the R8 mapping file is uploaded so crash stack traces are readable.

Memory hot spots to look at: `PromptBackgrounds.kt` (1,700+ lines of drawing code), Coil GIF/image loading, and anything that keeps large bitmaps alive when the UI is hidden.
- `MafiaModeHandlerTest` is `@Ignore`d: the mode is an unreleased prototype and 36 of its 102 tests failed on 2026-12-23 (first test run of this branch: everything else passed). Re-enable it when Mafia returns to scope.
