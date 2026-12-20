Planning Toucan 1.0.3 release for 5/2/26

Some items to address after user testing 
- Multiplayer lobby
  - Need to detect if the network permissions are enabled
  - Provide warning and path to settings for user because we cannot find lobbies without that permission
  - Is there any way to persist the lobby between game sessions? Play again seems to disconnect the clients.
- Funny Birds changes
  - The countdown clock scaling up and down needs to be removed, it interrupts the user input flow
  - Need a results screen for each vote so that we highlight whose prompt won the funny battle. 
    - Need an animation 
    - Needs to assign points to the winner visually
    - Adds a nice breather between voting rounds
  - We need to avoid duplicate prompts in the same game session, all prompts need to be unique across all rounds
  - The emotes that fly across the screen are funny, however they block user input, they should not be clickable or interrupt user clicks
- It Takes Tou 
  - Need to vet some of the prompts and ensure the underlying decks are consistent 
    - For ex: we have an issue with the going deeper deck being too sexual and its included in the basic pack
    - Basic packs should be "family friendly"
    - Premium content can be more focused and "risque"
  - Reorganize the collections, split them up
    - Collections should be focused on a situation or group?
    - Decks should be subsets focused on the collection
    - For ex: I wouldn't want to play the risque with my family on accident
- Toucan Party 
  - Test that we have removed all alcohol references
  - Is it still fun and engaging
  - Test the wild card events
  - Organize some collections in a similar manner of it takes tou 
  