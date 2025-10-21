# BVA Analysis for CLASS-NAME

## Method 1: ```public game_Setup()```
### Step 1-3 Results
|        | Input                    | (if more to consider for input)  | Output                                      |
| ------ | ------------------------ | -------------------------------- | ------------------------------------------- |
| Step 1 | Initial `isFacedUp` flag | Initially false, changed to true | `false` before `setFacedUp()`, `true` after |
| Step 2 | Boolean                  | Domain: {false, true}            | Boolean (whether card is face-up)           |
| Step 3 | `false` (default)        | `true` (after `setFacedUp()`)    | `false`, then `true`                        |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION
|             | System under test                              | Expected output                    | Implemented? |
| ----------- | ---------------------------------------------- | ---------------------------------- | ------------ |
| Test Case 1 | New card created (default `isFacedUp = false`) | `checkIfFacedUp()` returns `false` | ✅            |
| Test Case 2 | Call `setFacedUp()` on card                    | `checkIfFacedUp()` returns `true`  | ✅            |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
