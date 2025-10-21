# BVA Analysis for GAME

## Method 1: ```public void playReverseCard(int playerIndex, int index1, int index2, int targetIndex)```
### Step 1-3 Results
|        | Input                                                                                                          | (if more to consider for input)                                          | Output                                                  |
|--------|----------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------|---------------------------------------------------------|
| Step 1 | int playerIndex[0, numberOfPlayers - 1], int index1 [0, player.getHandSize() - 1], int index2, int targetIndex | card types at both indices must be same Cat type; target must have cards | two cards removed from player, one card get from target |
| Step 2 | int, int, int, int                                                                                             | card types; index bounds; card type matching; distinct indices           | void or Exception                                       | 
| Step 3 | (0, 0, 1, 1),(-1, 0, 1, 1),(0, 0, 0, 1), (0, 0, 99, 1)                                                         | same CatType, different CatTypes, non-CatType, target with empty hand    | action performed; or UnsupportedOperationException      |

### Step 4: Test Case Design

|                   | System under test                                                                            | Expected output                                                              | Implemented?         |
|-------------------|----------------------------------------------------------------------------------------------|------------------------------------------------------------------------------|----------------------|
| Test Case 1       | Valid player index,cardIndex 1,cardIndex 2,Valid targetPlayer index, with two same Cat cards | 2 cards removed from player, 1 card randomly get from targetPlayer           | :white_check_mark:   |
| Test Case 2       | Invalid playerIndex = -1                                                                     | Throws UnsupportedOperationException (INVALID_PLAYER_INDEX)                  | :white_check_mark:   |
| Test Case 3       | Two card index are same, index1 == index2                                                    | Throws UnsupportedOperationException (NO_CAT_PAIR_IN_HAND)                   | :white_check_mark:   |
| Test Case 4       | Two card type are CAT card but different, CAT_ONE, CAT_TWO                                   | Throws UnsupportedOperationException (NO_CAT_PAIR_IN_HAND)                   | :white_check_mark:   |
| Test Case 5       | Two card type are same but not CAT, SKIP, SKIP                                               | Throws UnsupportedOperationException (NO_CAT_PAIR_IN_HAND)                   | :white_check_mark:   |
| Test Case 6       | When target player is dead                                                                   | Throws UnsupportedOperationException (TARGET_INVALID_EXCEPTION)              | :white_check_mark:   |
| Test Case 7       | When target player has no card                                                               | Throws UnsupportedOperationException (TARGET_INVALID_EXCEPTION)              | :white_check_mark:   |
| Test Case 8       | Valid case: assert CAT cards are removed from current player's hand                          | Two CAT card are removed from current player's hand                          | :white_check_mark:   |
| Test Case 9       | Valid case: assert the stolen card added to current player's hand                            | Current player's hand contains one more card after action                    | :white_check_mark:   |
| Test Case 10      | one of the card index < 0 (cardIndex = -1)                                                   | Throw NO_CAT_PAIR_IN_HAND_EXCEPTION                                          | :white_check_mark:   |
| Test Case 11      | one of the card index >= handsize (handsize = 3, cardIndex = 3)                              | Throw NO_CAT_PAIR_IN_HAND_EXCEPTION                                          | :white_check_mark:   |
| Test Case 12      | Invalid TargetIndex = -1                                                                     | Throws UnsupportedOperationException (INVALID_PLAYER_INDEX)                  | :white_check_mark:   |
| Test Case 13      | index1 > index2 (e.g. index1 = 3, index2 = 1), both valid CAT cards                          | Remove index1 first then index2, ensures correct removal order               | :white_check_mark:   |
| Test Case 14      | index1 < index2 (e.g. 1 < 3), both valid CAT cards                                           | Remove at index2 first, then at index1; steals a card and returns its type   | :white_check_mark:    |


## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
