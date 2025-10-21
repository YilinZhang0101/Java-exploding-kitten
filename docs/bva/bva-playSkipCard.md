# BVA Analysis for Game

## Method 1: ```public void playSkipCard(int playerIndex, int cardIndex)```
### Step 1-3 Results
|        | Input                                                                                  | (if more to consider for input)                              | Output                                                       |
|--------|----------------------------------------------------------------------------------------|--------------------------------------------------------------|--------------------------------------------------------------|
| Step 1 | int playerIndex [0, numberOfPlayers - 1], int cardIndex [0, player.getHandSize() - 1]  | player must be current and alive; index of the card must be SKIP | player turn ends, card removed from hand, next player begins |
| Step 2 | int, int                                                                               | player index, card index                                     | void or exception                                            | 
| Step 3 | 0 (valid), handSize-1 (valid), -1 (invalid), >=handSize (invalid)                      | next player is dead                                          | next player turn, exception                                  |

### Step 4: Test Case Design

|              | System under test                                            | Expected output                                                | Implemented?        |
|--------------|--------------------------------------------------------------|----------------------------------------------------------------|---------------------|
| Test Case 1  | Valid player, valid cardIndex 0                              | Card removed, player turn ends, next player                    | :white_check_mark:  |
| Test Case 2  | invalid cardIndex -1                                         | Throws UnsupportedOperationException for invalid index         | :white_check_mark:  |
| Test Case 3  | index >= handSize                                            | Throws UnsupportedOperationException                           | :white_check_mark:  |
| Test Case 4  | skip, but next player dead                                   | Current player ends, skip dead player, move to the next player | :white_check_mark:  |
| Test Case 5  | skip card>=2, select the second one                          | Only selected Skip card is removed, others remain              | :white_check_mark:  |
| Test Case 6  | player index < 0 (playerIndex = -1, cardIndex = 0)           | Throw INVALID_PLAYER_INDEX_EXCEPTION                           | :white_check_mark:  |
| Test Case 7  | player index >= numPlayers (playerIndex = 10, cardIndex = 0) | Throw INVALID_PLAYER_INDEX_EXCEPTION                           | :white_check_mark:  |
| Test Case 8  | card type is not SKIP                                        | Throw NOT_A_SKIP_CARD_EXCEPTION                                | :white_check_mark:  |


## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
