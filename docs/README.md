# Toucan Documentation

Start here. Each entry is tagged:

- **Current** - kept up to date with the code
- **Reference** - accurate guidance, may lag a little behind the code
- **History** - records how something was built; do not treat as the current design
- **Idea** - proposals that are not implemented

## Start here

| Doc | Status | What it covers |
|-----|--------|----------------|
| [../README.md](../README.md) | Current | Overview, build, run, layout |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Current | Modules, navigation, state, platform code, monetization |
| [architecture/multiplayer.md](architecture/multiplayer.md) | Current | Protocol, joining, reconnect and kick rules |
| [release/RELEASING.md](release/RELEASING.md) | Current | Signing, version bumps, store requirements, test checklist |
| [../CLAUDE.md](../CLAUDE.md) | Current | Context and gotchas for AI-assisted work |

## Architecture

| Doc | Status |
|-----|--------|
| [architecture/state-persistence.md](architecture/state-persistence.md) | Reference - lifecycle and singleton view model rationale |
| [architecture/collection-system.md](architecture/collection-system.md) | Reference - collections, unlock states, premium access |
| [architecture/network-architecture.md](architecture/network-architecture.md) | History - original multiplayer design; superseded by `multiplayer.md` |

## Content

| Doc | Status |
|-----|--------|
| [content/collections-catalog.md](content/collections-catalog.md) | Current - every collection, deck and prompt count |
| [content/deck-development-guide.md](content/deck-development-guide.md) | Reference |
| [content/deck-json-schemas.md](content/deck-json-schemas.md) | Reference |
| [content/new-deck-template.md](content/new-deck-template.md) | Reference |
| [content/content-guidelines.md](content/content-guidelines.md) | Reference |
| [content/content-expansion-guide.md](content/content-expansion-guide.md) | Reference |

## Game design

| Doc | Status |
|-----|--------|
| [game-design/game-spec.md](game-design/game-spec.md) | History - written when Toucan was a single drinking game |
| [game-design/mafia-gamemode.md](game-design/mafia-gamemode.md) | Idea / prototype - the mode is hidden from release builds |

## Monetization and store setup

| Doc | Status |
|-----|--------|
| [iap/android-billing-setup.md](iap/android-billing-setup.md) | Current - Play Console setup and testing for Android purchases |
| [iap/monetization-strategy.md](iap/monetization-strategy.md) | Reference |
| [iap/iap-implementation-checklist.md](iap/iap-implementation-checklist.md) | Reference |
| [iap/iap-monetization-and-testing.md](iap/iap-monetization-and-testing.md) | Reference |
| [setup/app-store-connect-iap-setup.md](setup/app-store-connect-iap-setup.md) | Reference |
| [setup/ios-setup-guide.md](setup/ios-setup-guide.md) | Reference |

## Releases

| Doc | Status |
|-----|--------|
| [release/RELEASING.md](release/RELEASING.md) | Current |
| [release/release-strategy.md](release/release-strategy.md) | Reference |
| [release/103_release.md](release/103_release.md), [release/103_progress.md](release/103_progress.md) | In progress - 1.0.3 is code-complete except Wild Card device testing; versions not yet bumped |

## Ideas (not built)

[ideas/](ideas/): Creator mode, Decide, Reflect, Starter widget, custom prompts, and daily-challenge
research when available.

## Archive (history)

- [archive/party-prompt-phases/](archive/party-prompt-phases/) - Spotlight / Challenge / Wild Card prompt types, build logs
- [archive/multiplayer-build/](archive/multiplayer-build/) - the original four-phase multiplayer build
- [archive/notes/](archive/notes/) - early brainstorming notes

## Keeping docs healthy

- When you change behaviour described in a **Current** doc, update it in the same change.
- Don't write new "PHASE_X_COMPLETE" files; put durable design in `architecture/` and move
  build logs to `archive/` when done.
- Date and status-stamp anything that describes work in progress.
