# BVA Analysis for GAME

## Method 1: ```public void setCurrentPlayerTurn(int i)```
### Step 1-3 Results
|        | Input `i`         | (more input?) | Output                                                                 |
| ------ | ----------------- | ------------- | ---------------------------------------------------------------------- |
| Step 1 | Index of player   | No            | `currentPlayerTurn` is updated or `IllegalArgumentException` is thrown |
| Step 2 | Integer (bounded) | No            | Void or Exception                                                      |
| Step 3 | `-1, 0, 1, 2`     | No            | Exception (for -1 and 2), Success (for 0 and 1)                        |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION

|             | System under test          | Expected output                  | Implemented? |
| ----------- | -------------------------- | -------------------------------- | -------- |
| Test Case 1 | `setCurrentPlayerTurn(-1)` | Throw `IllegalArgumentException` |          |
| Test Case 2 | `setCurrentPlayerTurn(0)`  | Sets `currentPlayerTurn = 0`     |          |
| Test Case 3 | `setCurrentPlayerTurn(1)`  | Sets `currentPlayerTurn = 1`     |          |
| Test Case 4 | `setCurrentPlayerTurn(2)`  | Throw `IllegalArgumentException` | ✅        |




## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
