
# BVA Analysis for GAME

## Method 1: ```playAttackCard(int cardIndex)```
### Step 1-3 Results
|        | Input                                           | (if more to consider for input)                         | Output                                                     |
|--------|-------------------------------------------------|---------------------------------------------------------|------------------------------------------------------------|
| Step 1 | numberOfPlayers, currentPlayerTurn, cardIndex   | currentPlayerAlive, otherPlayersAliveStatus             | numberOfAttacks updated; attackCounter set; turn changes   |
| Step 2 | int, int, int                                   | boolean[] for player alive status                       | int (numberOfAttacks), int (attackCounter), int (turns)    |
| Step 3 | numberOfPlayers: 1, 2, 3+                       | currentPlayerTurn: -1, 0, maxIndex <br> cardIndex: 0    | exception, correct attack execution, turn switch           |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION

|              | System under test                            | Expected output                                                 | Implemented? |
|--------------|----------------------------------------------|-----------------------------------------------------------------|--------------|
| Test Case 1  | 2 players, playAttackCard()                  | Target is the other player                                      | ✅ Yes        |
| Test Case 2  | 1 player Game creation                       | Should throw exception or fail gracefully                       | ✅ Yes        |
| Test Case 3  | `setCurrentPlayerTurn(0)`                    | Next alive player is 1                                          | ✅ Yes        |
| Test Case 4  | `setCurrentPlayerTurn(numPlayers - 1)`       | Target wraps around to index 0                                  | ✅ Yes        |
| Test Case 5  | `setCurrentPlayerTurn(-1)`                   | Should throw `IllegalArgumentException`                         | ✅ Yes        |
| Test Case 6  | call `playAttack()` twice                    | Number of attacks becomes 4                                     | ✅ Yes        |
| Test Case 7  | middle player dead, playAttack()             | Skips dead player, targets next alive                           | ✅ Yes        |
| Test Case 8  | only one player alive, rest dead             | Should not crash (or throw safely)                              | ✅ Yes        |
| Test Case 9  | playAttack, then setTurnToTargetedIndex()    | Turn updates, currentPlayerNumberOfTurns == total attacks (2/4) | ✅ Yes        |
| Test Case 10 | cardIndex = 0, but card type is not ATTACK   | Throws IllegalArgumentException with "Not an Attack card"       | ✅ Yes        |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
