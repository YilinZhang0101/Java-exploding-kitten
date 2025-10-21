# BVA Analysis for GAME

## Method 1: ```public int getCurPlayerNumOfTurns()```
### Step 1-3 Results
|        | Input                                                            | (if more to consider for input)                    | Output                         |
| ------ | ---------------------------------------------------------------- | -------------------------------------------------- | ------------------------------ |
| Step 1 | Current player's remaining turns (int)                           | Value is set using `setCurPlayerNumOfTurns(int n)` | Number of turns left (int)     |
| Step 2 | Integer input, bounded positive domain                           | Valid range: \[0, Integer.MAX\_VALUE]              | Output is also int             |
| Step 3 | Boundary values: <br>0 (min), 1, 2 (typical), Integer.MAX\_VALUE | For robustness, consider -1 (invalid input)        | Expected values returned as-is |

### Step 4:
##### All-combination or each-choice: each-choice

|                 | System under test (`setCurPlayerNumOfTurns(n)` → `getCurPlayerNumOfTurns()`) | Expected output | Implemented? |
| --------------- | ---------------------------------------------------------------------------- | --------------- |--------------|
| Test Case 1     | `setCurPlayerNumOfTurns(0)`                                                  | `0`             | ✅            |
| Test Case 2     | `setCurPlayerNumOfTurns(1)`                                                  | `1`             | ✅            |
| **Test Case 3** | `setCurPlayerNumOfTurns(2)`                                                  | `2`             | ✅            |
| Test Case 4     | `setCurPlayerNumOfTurns(3)`                                                  | `3`             | ✅            |
| Test Case 5     | `setCurPlayerNumOfTurns(Integer.MAX_VALUE)`                                  | `2_147_483_647` | ✅            |




## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
