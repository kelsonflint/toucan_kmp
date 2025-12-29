# The Goal
We will publish Toucan to the Google Play Store and the Apple App Store under our LLC in.
Q2 2026 will be the target date. 

## Game Modes
For initial release, we will provide 3 game modes. Party, It Takes Tou, and Talk About It.
Toucan party mode will have collections of decks. The made idea is to make the first collection
free and make the other collections purchasable (for like $1). 

The Trivia and Charades game modes are not fully fleshed out yet. They can be omitted for
now from the game mode selection options. 

## Monetization
Collections/Packs can be unlocked through 2 ways, a purchase or promo code. The promo code 
will allow for easy beta testing and help me distribute this to my friends in early stages.
In app purchases will likely need to be implemented per platform. 

## DEV TODO 
- Make collections unlockable
  - Create modal view for collection details and purchase options
  - add persistence for locked/unlocked states (restore purchases)
  - build promo code backdoor
  - Add descriptions and artwork to make each collection unique
- Add holistic settings view for user preferences 
  - Accessible from in game or other views
  - Dark/Light mode
  - Prompt filters
  - Purchase history
  - Maybe some BI data about user usage
- Purchasing/monetizing
  - Explore ad frameworks/libraries
  - Explore purchasing process for iOS and Android respectively
- Release cycle
  - Figure out how to package and upload the .apk and .ipa files
  - Consider building/importing a logs/metrics layer to monitor usage
- Bugfixes
  - Make virus scrollable
  - Fix charades orientation locking/unlocking
  - Add get ready delay countdown to charades view model
  - Fix Settings promo codes

## Business TODO
- Learn about marketing
- Launch website / social media for Toucan
- Validate all of the prompts before release
  - Ensure all decks have at least 100 prompts
  - Rename/omit some prompt types
  - Remove wild decks before initial app review
  - Add additional collection 
- Add pixel art animations
  - Use Coil
  - Make some simple Toucan gifs using Piskel