# BVA Analysis for Game

## Method 1: ```getCurNumOfAlivePlayers()```
### Step 1-3 Results
|        | Input                                                           | (if more to consider for input)       | Output                                |
| ------ | --------------------------------------------------------------- | ------------------------------------- | ------------------------------------- |
| Step 1 | List of Players (some alive, some dead)                         | Player status set by `setIsDead()`    | Number of alive players (int)         |
| Step 2 | Integer domain: number of alive players                         | Range: \[0, total number of players]  | Integer output (non-negative)         |
| Step 3 | Boundary values: 0 alive, 1 alive, 2 alive, all alive, all dead | For 2-player game, values = {0, 1, 2} | Output matches count of alive players |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION

|             | System under test (Players’ status)       | Expected output        | Implemented?         |
|-------------| ----------------------------------------- | ---------------------- |----------------------|
| Test Case 1 | One alive, one dead                       | 1                      | ✅                    |
| Test Case 2 | Both players are dead                     | 0                      | ✅                    |


## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
