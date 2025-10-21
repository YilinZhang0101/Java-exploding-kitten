# Software Requirement Document

### User Story 1: Game Setup Phase
As a player of Exploding Kittens, I want the game to automatically perform all setup steps when I start a new game, so that I can begin playing immediately without manually organizing the deck and dealing cards.

#### Acceptance Criteria

1. :x: The game must only allow start if the number of players is between 2 and 4.
2. :x: Each player must receive exactly 5 random cards from the deck.
3. :x: Each player must also receive 1 Defuse card, other Defuse cards are placed in the deck.
4. :x: The number of Exploding Kitten cards added to the deck must equal the number of players minus 1.
5. :x: The deck must be shuffled both before and after the Exploding Kitten cards are added.
6. :x: The deck must be added every type of function card, with the quantity of each card matching the number of players.
7. :x: The deck must be shuffled both before and after all types of function cards are added.
8. :x: The turn order must be initialized and saved once setup is complete.

### User Story 2: “Exploding Kitten” Key Card
As a player, I want the system to handle what happens when I draw an Exploding Kitten card, so that the game enforces elimination or defusal correctly.

#### Acceptance Criteria

1. :x: When a player draws an Exploding Kitten, it should be shown to all the players.
2. :x: When a player draws an Exploding Kitten, the system checks his/her hand for a Defuse card.
3. :x: If the player has no Defuse, they are immediately eliminated; their hand is discarded and the Exploding Kitten card is removed from play.
4. :x: If the player has at least one Defuse, the system prompts them to play it or accept elimination, "Exploding Kitten" will be secretly put back in a specific location chosen by the player, no need to draw a card.
5. :x: Upon playing Defuse, the Defuse card moves to the discard pile and the player chooses a position in the deck to reinsert the Exploding Kitten.

### User Story 3: "Defuse" Key Card
As a player, I want to play a Defuse card after drawing an Exploding Kitten, so that I can stay in the game and send the bomb back into the deck.

#### Acceptance Criteria

1. :x: After drawing an Exploding Kitten and choosing to defuse, the system removes one Defuse card from the player’s hand to the discard pile.
2. :x: The system then lets the player select any position in the deck to reinsert the Exploding Kitten card.
3. :x: The deck order is updated without revealing card identities to other players.
4. :x: Play resumes with the next player in turn order.

### User Story 4: "Nope" Function Card
As a player, I want to play a “Nope” card to cancel another player’s action before it resolves,
so that I can block unwanted effects and protect my position.

#### Acceptance Criteria
1. :x: When a player uses “Nope,” the system immediately pauses resolution of the targeted action.
2. :x: The “Nope” card is removed from the player’s hand and placed in the discard pile.
3. :x: The original action card (e.g. Attack, Skip, Shuffle, See the Future, Favour, etc.) is moved to the discard pile without taking effect.
4. :x: After a “Nope” is played, the system opens a new opportunity window allowing any player to play another “Nope” (i.e. counter-Nope).
5. :x: If a counter-Nope is played, the counter-Nope is discarded and the originally targeted action proceeds as normal; all “Nope” cards in the chain remain in the discard pile.
6. :x: Once all “Nope” chaining ends, play resumes from the point immediately after the (canceled or allowed) action would have been resolved.
7. :x: The current player may then continue their turn (e.g., play more cards or draw a card)

### User Story 5: “See the Future” Function Card
As a player, I want to play a “See the Future” card to peek at the top 2 cards of the deck, so that I can plan my next moves accordingly.

#### Acceptance Criteria

1. :x: When a player uses “See the Future,” the system shows only the top 2 cards of the deck.
2. :x: Peeking does not change the order of any cards in the deck.
3. :x: The “See the Future” card is discarded to the discard pile after use.
4. :x: If fewer than 2 cards remain, all remaining cards are shown without error.
5. :x: The current player may then continue their turn (e.g., play more cards or draw a card)

### User Story 6: “Shuffle” Function Card
As a player, I want to play a “Shuffle” card to randomly shuffle the remaining deck, so that I can disrupt other players’ predictions.

#### Acceptance Criteria

1. :x: When a player uses “Shuffle,” the system randomly shuffles all cards remaining in the deck.
2. :x: The “Shuffle” card is discarded after use.
3. :x: No cards are drawn or otherwise altered during the shuffle.
4. :x: After shuffling, the current player may then continue their turn (e.g., play more cards or draw a card)

### User Story 7: “Attack” Function Card
As a player, I want to play an “Attack” card to end my turn without drawing, forcing the next player to take two turns, so that I reduce my risk of drawing an Exploding Kitten.

#### Acceptance Criteria

1. :x: Using “Attack” ends the current player’s turn immediately without drawing a card.
2. :x: The next player must complete two full turns in a row (each turn includes playing cards and drawing one card).
3. :x: The “Attack” card is discarded after use.
4. :x: If the next player is eliminated during those two turns, play resumes with the following player as normal.

### User Story 8: “Skip” Function Card
As a player, I want to play a “Skip” card to end my turn without drawing, so that I can avoid drawing a potentially dangerous card.

#### Acceptance Criteria

1. :x: Using “Skip” ends the current player’s turn immediately without drawing a card.
2. :x: The “Skip” card is discarded after use.
3. :x: No additional penalties or extra turns are imposed.
4. :x: Play immediately passes to the next player in turn order.

## Innovative Card
### User Story 9: "Name Cat" Function Card
As a player, I want to play a Favour card to change the next player’s name, and then draw a new card.

#### Acceptance Criteria

1. :x: When a player plays “Name Cat”, they need to input a name.
2. :x: The input name will be assigned to be the user name of the next person.
3. :x: The “Name Cat” card moves to the discard pile.
4. :x: The current player may then continue their turn (e.g., play more cards or draw a card).

### User Story 10: “Reverse” Function Card
As a player, I want to play a “Reverse” card to change the direction of play,
so that I can alter turn order to my strategic advantage.

#### Acceptance Criteria
1. :x: When a player uses “Reverse,” the system immediately flips the turn order direction (e.g., clockwise ↔ counter-clockwise).
2. :x: The “Reverse” card is removed from the player’s hand and placed in the discard pile.
3. :x: If only two players remain, playing “Reverse” has no effect on turn order or flow; the card is simply removed with no additional action.
4. :x: After reversing, play continues with the next player according to the new direction.
5. :x: The current player may then continue their turn (e.g., play more cards or draw a card). 
6. The direction remains effective until changed again by a new Reverse card.

### User Story 11: “X-ray” Function Card
As a player, I want to play an “X-ray” card to force another player to show his/ her first card to me, so that I can know one of his / her cards..

#### Acceptance Criteria

1. :x: When I play “X-ray,” I force the next person to show the first card( from left to right) of his /her.
2. :x: The first card of the next player will be shown to me.
3. :x: The “X-ray” card is discarded after use and placed into the discard pile.
4. :x: The current player may then continue their turn (e.g., play more cards or draw a card).

### User Story 12: "Cat card" Function Card
As a player, I want to play two identical Cat cards together to steal a random card from another player, so that I can gain an advantage without relying on draw cards.

#### Acceptance Criteria
1. :x: A single Cat card (e.g., Cat1, Cat2, Cat3, or Cat4) played alone has no effect and cannot be used.
2. :x: Cat cards must be played in a pair (two identical Cat cards) during the same turn to activate.
3. :x: When two identical Cat cards (e.g., Cat1 and Cat1) are played, the player selects a target player.
4. :x: The player who used the Cat cards selects one card at random from the target’s hand and adds it to their own hand.
5. :x: Both Cat cards are then moved to the discard pile..
6. :x: The current player may continue their turn as normal after using the Cat card pair (e.g., play more cards or draw a card).

### User Story 13: "Super" Function Card
I want to play a “Super” card to mimic the effect of any one function card (except Defuse and Cupid),
so that I can flexibly adapt my strategy by using the power I need at that moment.

#### Acceptance Criteria
1. :x: When I play “Super,” the system prompts me to choose exactly one function card effect from the available list (See the Future, Shuffle, Attack, Skip, Favour, Nope, Reverse, etc.), excluding Defuse, exploding cat and cat cards.
2. :x: Upon selection, the chosen effect is executed immediately as if that function card had been played.
3. :x: The “Super” card is removed from my hand and placed into the discard pile.
4. :x: No other cards (including the card whose effect was mimicked) are removed from or added to any deck or discard pile.
5. :x: After the effect resolves, I may continue my turn by playing more cards or ending my turn by drawing a card.
