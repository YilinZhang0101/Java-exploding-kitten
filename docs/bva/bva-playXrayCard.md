# BVA Analysis for Game

## Method 1: ```public Card playXRayCard(int playerIndex, int cardIndex)```
### Step 1-3 Results
|        | Input                                                                                   | (if more to consider for input)                                   | Output                                                           |
|--------|-----------------------------------------------------------------------------------------|-------------------------------------------------------------------|------------------------------------------------------------------|
| Step 1 | int playerIndex [0, numberOfPlayers - 1] , int cardIndex [0, player.getHandSize() - 1]  | player must be current and alive; index of the card must be X_RAY | return first card from next alive player's hand, or null if none |
| Step 2 | int, int                                                                                | player state; index validity; card type at index                  | Card or exception                                                | 
| Step 3 | 0 (valid), handSize-1 (valid), -1 (invalid), >=handSize (invalid)                       | next player is dead                                               | Card, null, or Exception                                         |
### Step 4: Test Case Design

|             | System under test                                            | Expected output                                                                                            | Implemented?         |
|-------------|--------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|----------------------|
| Test Case 1 | valid player, valid cardIndex 0                              | Card removed, player turn ends, next player                                                                | :white_check_mark:   |
| Test Case 2 | invalid cardIndex -1                                         | Throws UnsupportedOperationException with INVALID_XRAY_CARD_INDEX_EXCEPTION for invalid negative index     | :white_check_mark:   |
| Test Case 3 | index >= handSize (10)                                       | Throws UnsupportedOperationException with INVALID_XRAY_CARD_INDEX_EXCEPTION for invalid out of bound index | :white_check_mark:   |
| Test Case 4 | valid input, but next alive player has no card               | Returns null (no card to reveal)                                                                           | :white_check_mark:   |
| Test Case 5 | valid input, but next player is dead, find next player       | Skips dead player and see the first card of next alive player                                              | :white_check_mark:   |
| Test Case 6 | player index < 0 (playerIndex = -1, cardIndex = 0)           | Throw INVALID_PLAYER_INDEX_EXCEPTION                                                                       | :white_check_mark:   |
| Test Case 7 | player index >= numPlayers (playerIndex = 10, cardIndex = 0) | Throw INVALID_PLAYER_INDEX_EXCEPTION                                                                       | :white_check_mark:   |
| Test Case 8 | card type is not Xray                                        | Throw NOT_A_XRAY_CARD_EXCEPTION                                                                            | :white_check_mark:   |
| Test Case 9 | all other player are dead                                    | Throw NOT_A_XRAY_CARD_EXCEPTION                                                                            | :white_check_mark:   |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
