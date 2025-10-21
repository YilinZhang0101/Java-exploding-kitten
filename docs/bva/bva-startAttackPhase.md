# BVA Analysis for Game

## Method 1: ```public void startAttackPhase() ```
### Step 1-3 Results
| Step   | Input                                     | (More context)                         | Output                                                                |
| ------ | ----------------------------------------- | -------------------------------------- | --------------------------------------------------------------------- |
| Step 1 | `numberOfAttacks`, `players[]`            | current player index, alive/dead flags | updates currentPlayerTurn & currentPlayerNumberOfTurns                |
| Step 2 | `int`, `Player[]`                         | numeric + boolean type                 | side effects on internal fields (turn, attack count)                  |
| Step 3 | Values: 0, 1, 2, MAX\_INT; alive/dead mix | Boundary of attack count + player loop | changes to `currentPlayerTurn`, `numberOfAttacks`, or `attacked` flag |

### Step 4:
##### All-combination or each-choice: each-choice
|              | System under test                                                       | Expected output                                                             | Implemented?                                                         |
| ------------ | ----------------------------------------------------------------------- | --------------------------------------------------------------------------- | -------------------------------------------------------------------- |
| Test Case 1  | `numberOfAttacks = 2`, all players alive                                | `currentPlayerTurn` updated to next, `turns = 2`, `attacked = false`        | ✅ (testStartAttackPhase\_withNumberOfAttacksAndAlivePlayers)         |
| Test Case 2  | `numberOfAttacks = 0`, `currentPlayer` is dead                          | `incrementPlayerTurn()` is triggered and `currentPlayerTurn` skips to alive | ✅ (testStartAttackPhase\_whenCurrentPlayerDead\_shouldIncrementTurn) |




## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
